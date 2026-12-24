package com.azure.spring.dev.tools.dependency.support;

import com.azure.spring.dev.tools.dependency.configuration.DependencyProperties;
import com.azure.spring.dev.tools.dependency.metadata.maven.VersionRange;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class SpringInitializrMetadataReaderTest {
    private final RestClient restClient = RestClient.create();
    private final String actuatorInfoUrl = "https://start.spring.io/actuator/info";
    private final SpringInitializrMetadataReader springInitializrMetadataReader =
        new SpringInitializrMetadataReader(restClient, new DependencyProperties());

    @Test
    void lowerInclusive() {
        VersionRange versionRange = springInitializrMetadataReader.parseVersionRange("Spring Boot >=2.2.0.RELEASE and"
            + " <2.4.0.M1");
        Assertions.assertEquals("[2.2.0.RELEASE,2.4.0.M1)", versionRange.toRangeString());
    }

    @Test
    void lowerExclusive() {
        VersionRange versionRange = springInitializrMetadataReader.parseVersionRange("Spring Boot >2.2.0.RELEASE and"
            + " <2.4.0.M1");
        Assertions.assertEquals("(2.2.0.RELEASE,2.4.0.M1)", versionRange.toRangeString());
    }

    @Test
    void higherInclusive() {
        VersionRange versionRange = springInitializrMetadataReader.parseVersionRange("Spring Boot >2.2.0.RELEASE and"
            + " <=2.4.0.M1");
        Assertions.assertEquals("(2.2.0.RELEASE,2.4.0.M1]", versionRange.toRangeString());
    }

    @Test
    void higherExclusive() {
        VersionRange versionRange = springInitializrMetadataReader.parseVersionRange("Spring Boot >2.2.0.RELEASE and"
            + " <2.4.0.M1");
        Assertions.assertEquals("(2.2.0.RELEASE,2.4.0.M1)", versionRange.toRangeString());
    }

    @Test
    void readsCompatibleVersionsFromInitializrMetadata() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        DependencyProperties properties = new DependencyProperties();
        properties.getInitializr().setActuatorInfoUrl(actuatorInfoUrl);
        SpringInitializrMetadataReader reader = new SpringInitializrMetadataReader(builder.build(), properties);
        server.expect(requestTo(actuatorInfoUrl))
            .andExpect(method(HttpMethod.GET))
            .andRespond(withSuccess("""
                {
                  "bom-ranges": {
                    "spring-cloud-azure": {
                      "7.6.0": "Spring Boot >=4.0.0 and <4.3.0",
                      "6.6.0": "Spring Boot >=3.5.0 and <4.0.0"
                    },
                    "spring-cloud": {
                      "2026.0.0": "Spring Boot >=4.2.0"
                    }
                  }
                }
                """, MediaType.APPLICATION_JSON));

        Map<String, VersionRange> ranges = reader.getCompatibleSpringBootVersions("spring-cloud-azure");

        Assertions.assertEquals(2, ranges.size());
        Assertions.assertEquals("[4.0.0,4.3.0)", ranges.get("7.6.0").toRangeString());
        Assertions.assertEquals("[3.5.0,4.0.0)", ranges.get("6.6.0").toRangeString());
        server.verify();
    }

    @Test
    void propagatesInitializrHttpErrors() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        DependencyProperties properties = new DependencyProperties();
        properties.getInitializr().setActuatorInfoUrl(actuatorInfoUrl);
        SpringInitializrMetadataReader reader = new SpringInitializrMetadataReader(builder.build(), properties);
        server.expect(requestTo(actuatorInfoUrl)).andRespond(withStatus(HttpStatus.FORBIDDEN));

        Assertions.assertThrows(HttpClientErrorException.Forbidden.class,
            () -> reader.getCompatibleSpringBootVersions("spring-cloud-azure"));
        server.verify();
    }

    @Test
    @EnabledIfSystemProperty(named = "spring.initializr.live-test", matches = "true")
    void initializrEndpointIsAvailable() {
        Assertions.assertEquals(200,
            restClient.get().uri(actuatorInfoUrl).retrieve().toEntity(String.class).getStatusCode().value());
    }

    @Test
    void onlyLowerVersion() {
        VersionRange versionRange = springInitializrMetadataReader.parseVersionRange("Spring Boot >=3.1.0-M1");
        Assertions.assertEquals("3.1.0-M1", versionRange.toRangeString());
    }
}
