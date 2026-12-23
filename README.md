# GeoVerio for Java

JDK 17+, no runtime dependencies. Run `mvn verify` to execute the request fixtures and build the JAR. Use `mvn install` to install com.geoverio:geoverio-java:0.1.1 locally. Configure GEOVERIO_API_KEY on the server.

```java
import com.geoverio.GeoVerio;

class Example {
    public static void main(String[] args) throws Exception {
        var client = new GeoVerio();
        String report = client.ip("8.8.8.8");
        String matches = client.autocomplete("100 Main St");
        String rate = client.tax("95928");
        String estimate = client.paycheck(2000, "TX");
    }
}
```

Results are JSON strings. The quick paycheck uses biweekly gross pay. Use `new GeoVerio(key, Duration.ofSeconds(5))` for an explicit key and timeout. The default is eight seconds. Catch GeoVerio.ApiException and inspect status() for HTTP errors. Handle IOException and InterruptedException for transport failures.

[API documentation](https://www.geoverio.com/docs)

## Release builds

Use `mvn -Prelease clean verify` for the binary, sources and Javadoc JARs. The optional `central` profile requires a verified com.geoverio namespace, a published signing public key, a local GPG signing identity and Maven server credentials under ID `central`. Use both profiles together when staging a release. Automatic publication is disabled.

## License

Version 0.1.1 is distributed under the [MIT License](LICENSE).
