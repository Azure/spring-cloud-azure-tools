package com.azure.spring.reference.intellij.links;

import com.azure.spring.reference.intellij.enums.AzureService;

public class SampleLink implements Link {

    private static final String PATH_PATTERN = "https://github.com/Azure-Samples/azure-spring-boot-samples/tree/main/%s/%s/";
    private final String path;

    /**
     * Creates a link for a sample that follows the default repository layout.
     *
     * @param artifactId the artifact identifier
     * @param service the Azure service
     */
    public SampleLink(String artifactId, AzureService service) {
        this.path = PATH_PATTERN.formatted(service.getSampleRepoIdentifier(), artifactId);
    }

    public SampleLink(String path) {
        this.path = path;
    }

    @Override
    public String getName() {
        return "sample";
    }

    @Override
    public String getPath() {
        return path;
    }
}
