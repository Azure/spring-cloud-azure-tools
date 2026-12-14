package com.azure.spring.dev.tools.dependency.maven;

import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MavenResolverTest {
    @Test
    void readsManagedDependenciesFromARepository(@TempDir Path tempDir) throws Exception {
        Path repository = Files.createDirectory(tempDir.resolve("repository"));
        Path bomDirectory = Files.createDirectories(repository.resolve("test/example/bom/1.0"));
        Files.writeString(bomDirectory.resolve("bom-1.0.pom"), """
            <project xmlns="http://maven.apache.org/POM/4.0.0">
              <modelVersion>4.0.0</modelVersion>
              <groupId>test.example</groupId>
              <artifactId>bom</artifactId>
              <version>1.0</version>
              <packaging>pom</packaging>
              <dependencyManagement>
                <dependencies>
                  <dependency>
                    <groupId>test.example</groupId>
                    <artifactId>client</artifactId>
                    <version>2.0</version>
                  </dependency>
                </dependencies>
              </dependencyManagement>
            </project>
            """);

        try (MavenResolver resolver = new MavenResolver(tempDir.resolve("cache"))) {
            resolver.afterPropertiesSet();
            RemoteRepository fixture = new RemoteRepository.Builder("fixture", "default",
                repository.toUri().toString()).build();
            var result = resolver.getRepositorySystem().readArtifactDescriptor(
                resolver.getRepositorySystemSession(),
                new ArtifactDescriptorRequest(new DefaultArtifact("test.example:bom:pom:1.0"),
                    List.of(fixture), null));

            var managedArtifacts = result.getManagedDependencies().stream()
                .map(dependency -> dependency.getArtifact().toString())
                .toList();
            assertEquals(List.of("test.example:client:jar:2.0"), managedArtifacts);
        }
    }
}
