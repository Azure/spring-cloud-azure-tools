package com.azure.spring.dev.tools.dependency.support;

import com.azure.spring.dev.tools.dependency.configuration.DependencyProperties;
import com.azure.spring.dev.tools.dependency.metadata.azure.SpringCloudAzureSupportMetadata;
import org.springframework.web.client.RestClient;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

/**
 * Read SpringCloudAzure supportStatus from https://raw.githubusercontent
 * .com/Azure/azure-sdk-for-java/main/sdk/spring/pipeline/spring-cloud-azure-supported-spring.json
 */
public class SpringCloudAzureSupportMetadataReader {

    private final RestClient restClient;
    private final String supportMetadataUrl;
    private final JsonMapper jsonMapper;

    public SpringCloudAzureSupportMetadataReader(RestClient restClient,
                                                 DependencyProperties dependencyProperties,
                                                 JsonMapper jsonMapper) {
        this.restClient = restClient;
        this.supportMetadataUrl = dependencyProperties.getAzure().getSupportMetadataUrl();
        this.jsonMapper = jsonMapper;
    }

    /**
     * Get the SpringCloudAzure supportStatus of SpringBoot versions, such as "SUPPORTED", "END_OF_LIFE", "TODO"
     * @return list of SpringCloudAzureSupportMetadata
     */
    public List<SpringCloudAzureSupportMetadata> getAzureSupportMetadata() {
        // Github always return text/plain
        String response = this.restClient.get().uri(supportMetadataUrl).retrieve().body(String.class);
        try {
            return this.jsonMapper.readValue(response, new TypeReference<List<SpringCloudAzureSupportMetadata>>() { });
        } catch (JacksonException e) {
            throw new IllegalStateException(e);
        }
    }

}
