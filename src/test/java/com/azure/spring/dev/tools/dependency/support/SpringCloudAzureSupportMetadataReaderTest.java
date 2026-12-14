package com.azure.spring.dev.tools.dependency.support;

import com.azure.spring.dev.tools.dependency.configuration.DependencyProperties;
import com.azure.spring.dev.tools.dependency.metadata.azure.SpringCloudAzureSupportMetadata;
import com.azure.spring.dev.tools.dependency.metadata.azure.SupportStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@SpringBootTest(properties = "debug=false")
class SpringCloudAzureSupportMetadataReaderTest {
    @Test
    void readsAzureSupportMetadataServedAsPlainText(@Autowired JsonMapper jsonMapper) {
        String metadataUrl = "https://example.test/support";
        DependencyProperties properties = new DependencyProperties();
        properties.getAzure().setSupportMetadataUrl(metadataUrl);
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(metadataUrl)).andRespond(withSuccess("""
            [{
              "spring-boot-version": "4.2.0",
              "spring-cloud-version": "2026.0.0",
              "supportStatus": "SUPPORTED",
              "futureField": true
            }]
            """, MediaType.TEXT_PLAIN));

        SpringCloudAzureSupportMetadataReader reader =
            new SpringCloudAzureSupportMetadataReader(builder.build(), properties, jsonMapper);
        List<SpringCloudAzureSupportMetadata> result = reader.getAzureSupportMetadata();
        assertEquals(1, result.size());
        SpringCloudAzureSupportMetadata metadata = result.get(0);
        assertEquals("4.2.0", metadata.getSpringBootVersion());
        assertEquals("2026.0.0", metadata.getSpringCloudVersion());
        assertEquals(SupportStatus.SUPPORTED, metadata.getSupportStatus());
        server.verify();
    }

}
