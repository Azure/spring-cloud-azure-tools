package com.azure.spring.reference.intellij.links;

public class GitHubLink implements Link {

    private static final String PATH_PATTERN = "https://github.com/Azure/azure-sdk-for-java/tree/com.azure.spring+spring-cloud-azure-dependencies_%s/sdk/%s/%s";
    private final String path;

    public GitHubLink(String path) {
        this.path = path;
    }

    public GitHubLink(String artifactId, String version, boolean isBom) {
        this.path = PATH_PATTERN.formatted(version, isBom ? "boms" : "spring", artifactId);
    }

    @Override
    public String getName() {
        return "github";
    }

    @Override
    public String getPath() {
        return path;
    }
}
