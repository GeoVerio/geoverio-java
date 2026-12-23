package com.geoverio;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class CheckClient {
    public static void main(String[] args) throws Exception {
        var calls = new ArrayList<String>();
        var client = new GeoVerio("demo", Duration.ofSeconds(1), request -> {
            if (!"Bearer demo".equals(request.headers().firstValue("Authorization").orElseThrow()))
                throw new AssertionError("auth");
            calls.add(request.uri().toString());
            return new GeoVerio.Result(calls.size() == 5 ? 429 : 200, "{}");
        });
        if (!client.ip("8.8.8.8").equals("{}")) throw new AssertionError();
        client.autocomplete("A & B");
        client.tax("12345");
        client.paycheck(2000, "TX");
        if (!calls.equals(List.of(
            "https://ip.geoverio.com/v1/ip/8.8.8.8",
            "https://autocomplete.geoverio.com/v1/autocomplete?q=A+%26+B",
            "https://tax.geoverio.com/v1/tax?address=12345",
            "https://payroll.geoverio.com/v1/paycheck/quick?gross=2000.0&state=TX&frequency=biweekly"
        ))) throw new AssertionError(calls);
        try {
            client.tax("12345");
            throw new AssertionError("expected HTTP error");
        } catch (GeoVerio.ApiException ex) {
            if (ex.status() != 429) throw ex;
        }
        System.out.println("Offline checks passed");
    }
}
