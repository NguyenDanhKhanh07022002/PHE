package com.lineage.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "lineage")
public class LineageProperties {

    private final Jwt jwt = new Jwt();
    private final OAuth oauth = new OAuth();
    private final App app = new App();
    private final Storage storage = new Storage();
    private final Features features = new Features();

    @Data
    public static class Jwt {
        private String secret = "change-me";
        private long accessMinutes = 30;
        private long refreshDays = 30;
    }

    @Data
    public static class OAuth {
        /** Dev-only: accept mobile OAuth payloads without server-side token verification */
        private boolean trustMobileTokens = false;
    }

    @Data
    public static class App {
        private String baseUrl = "http://localhost:8080";
    }

    @Data
    public static class Storage {
        private String localDir = "./uploads";
    }

    @Data
    public static class Features {
        private boolean googleCalendarSync = false;
    }
}
