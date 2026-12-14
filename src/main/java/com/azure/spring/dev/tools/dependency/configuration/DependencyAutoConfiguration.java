package com.azure.spring.dev.tools.dependency.configuration;

import com.azure.spring.dev.tools.dependency.support.SpringBootReleaseNotesReader;
import com.azure.spring.dev.tools.dependency.support.SpringCloudAzureCurrentVersionReader;
import com.azure.spring.dev.tools.dependency.support.SpringCloudAzureSupportMetadataReader;
import com.azure.spring.dev.tools.dependency.support.SpringInitializrMetadataReader;
import com.azure.spring.dev.tools.dependency.support.SpringProjectMetadataReader;
import io.spring.initializr.versionresolver.MavenVersionResolver;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(DependencyProperties.class)
public class DependencyAutoConfiguration {

    @Bean
    public MavenVersionResolver dependencyManagementVersionResolver() throws IOException {
        return MavenVersionResolver.withCacheLocation(Files.createTempDirectory("version-resolver"
            + "-cache-"));
    }

    @Bean
    public SpringProjectMetadataReader springBootReleaseMetadataReader(RestClient restClient,
                                                                       DependencyProperties properties) {
        return new SpringProjectMetadataReader(restClient, properties);
    }

    @Bean
    public SpringCloudAzureSupportMetadataReader springCloudAzureSupportedMetadataReader(RestClient restClient,
                                                                                         DependencyProperties properties,
                                                                                         JsonMapper jsonMapper) {
        return new SpringCloudAzureSupportMetadataReader(restClient, properties, jsonMapper);
    }

    @Bean
    public SpringInitializrMetadataReader springCloudVersionRangesMetadataReader(RestClient restClient,
                                                                                 DependencyProperties properties) {
        return new SpringInitializrMetadataReader(restClient, properties);
    }

    @Bean
    public SpringCloudAzureCurrentVersionReader springCloudAzureCurrentVersionReader(RestClient restClient,
                                                                                     DependencyProperties properties) {
        return new SpringCloudAzureCurrentVersionReader(restClient, properties);
    }

    @Bean
    public SpringBootReleaseNotesReader springBootReleaseNotesReader(RestClient restClient,
                                                                     DependencyProperties properties) {
        return new SpringBootReleaseNotesReader(restClient, properties);
    }

}
