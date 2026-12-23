package com.geoverio;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Thread-safe GeoVerio client. Each operation returns the response JSON as text. */
public final class GeoVerio {
    private final String key;
    private final Duration timeout;
    private final Sender sender;

    record Result(int status, String json) {}
    interface Sender {
        Result send(HttpRequest request) throws IOException, InterruptedException;
    }

    public static final class ApiException extends IOException {
        private final int status;
        ApiException(int status) {
            super("GeoVerio HTTP " + status);
            this.status = status;
        }
        public int status() { return status; }
    }

    public GeoVerio() {
        this(System.getenv("GEOVERIO_API_KEY"), Duration.ofSeconds(8));
    }

    public GeoVerio(String key, Duration timeout) {
        this(key, timeout, transport(timeout));
    }

    GeoVerio(String key, Duration timeout, Sender sender) {
        if (key == null || key.isBlank() || key.contains("\n") || key.contains("\r"))
            throw new IllegalArgumentException("Invalid GeoVerio key");
        this.key = key.strip();
        this.timeout = timeout;
        this.sender = sender;
    }

    private static Sender transport(Duration timeout) {
        var client = HttpClient.newBuilder().connectTimeout(timeout)
            .followRedirects(HttpClient.Redirect.NEVER).build();
        return request -> {
            var response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return new Result(response.statusCode(), response.body());
        };
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String request(String url) throws IOException, InterruptedException {
        var req = HttpRequest.newBuilder(URI.create(url)).timeout(timeout)
            .header("Authorization", "Bearer " + key).GET().build();
        var response = sender.send(req);
        if (response.status() != 200) throw new ApiException(response.status());
        return response.json();
    }

    public String ip(String address) throws IOException, InterruptedException {
        if (!address.matches("[0-9a-fA-F:.]+") || address.matches("[.]+"))
            throw new IllegalArgumentException("Invalid IP");
        return request("https://ip.geoverio.com/v1/ip/" + encode(address));
    }

    public String autocomplete(String q) throws IOException, InterruptedException {
        return request("https://autocomplete.geoverio.com/v1/autocomplete?q=" + encode(q));
    }

    public String tax(String address) throws IOException, InterruptedException {
        return request("https://tax.geoverio.com/v1/tax?address=" + encode(address));
    }

    public String paycheck(double gross, String state) throws IOException, InterruptedException {
        if (!Double.isFinite(gross) || gross <= 0) throw new IllegalArgumentException("Invalid gross pay");
        return request("https://payroll.geoverio.com/v1/paycheck/quick?gross=" + gross +
            "&state=" + encode(state) + "&frequency=biweekly");
    }
}
