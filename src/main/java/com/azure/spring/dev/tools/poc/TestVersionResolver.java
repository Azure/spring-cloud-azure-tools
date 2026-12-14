package com.azure.spring.dev.tools.poc;

import com.azure.spring.dev.tools.dependency.maven.MavenResolver;
import org.eclipse.aether.RepositorySystem;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.resolution.ArtifactDescriptorException;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TestVersionResolver {
    public static void main(String[] args) throws Exception {
        /**
         * SPRING_BOOT_VERSION = '2.6.5'
         * SPRING_CLOUD_VERSION = '2021.0.1'
         *
         * ROOT_POMS = [
         *     'org.springframework.boot:spring-boot-starter-parent;{}'.format(SPRING_BOOT_VERSION),
         *     'org.springframework.boot:spring-boot-dependencies;{}'.format(SPRING_BOOT_VERSION),
         *     'org.springframework.cloud:spring-cloud-dependencies;{}'.format(SPRING_CLOUD_VERSION)
         * ]
         */
        String groupId = "org.springframework.boot";
        String artifactId = "spring-boot-dependencies";
        String version ="3.0.0-M2";// "2.6.5";
        String springCloudVersion = "2022.0.0-M2";
        String springCloudVersionSpringBoot2= "2021.0.1";

        Path cacheLocation = Paths.get("~/ss"); // Paths.get("~/.m2/repository");//Files.createTempDirectory("version-resolver-cache-");
        System.out.println("Cache location: " + cacheLocation);
        try (MavenResolver resolver = new MavenResolver(cacheLocation)) {
            resolver.afterPropertiesSet();
            printManagedDependencies(resolver, groupId, version, springCloudVersion);
        }
    }

    private static void printManagedDependencies(MavenResolver resolver, String groupId, String version,
                                                  String springCloudVersion) {
        RepositorySystem repositorySystem = resolver.getRepositorySystem();
        RepositorySystemSession session = resolver.getRepositorySystemSession();
        DefaultArtifact springBootParent = new DefaultArtifact(groupId + ":spring-boot-starter-parent:" + version);
        DefaultArtifact springBootDependencies = new DefaultArtifact(groupId + ":spring-boot-dependencies:" + version);
        DefaultArtifact springCloudDependencies = new DefaultArtifact("org.springframework"
            + ".cloud:spring-cloud-dependencies:"+springCloudVersion);


        List<String> generated = Stream.of(springBootParent, springBootDependencies, springCloudDependencies)
                                       .flatMap(artifact -> {
                                           try {
                                               return getManagedDependencies(repositorySystem, session, artifact);
                                           } catch (ArtifactDescriptorException e) {
                                               throw new RuntimeException(e);
                                           }
                                       })
                                       .map(Dependency::getArtifact)
                                       .map(d -> String.format("%s:%s;%s", d.getGroupId(), d.getArtifactId(),
                                           d.getVersion()))
                                       .distinct()
                                       .sorted()
                                       //            .forEach(System.out::println);

                                       .collect(Collectors.toList());

        generated.forEach(System.out::println);
    }

    private static Stream<Dependency> getManagedDependencies(RepositorySystem repositorySystem,
                                                             RepositorySystemSession session, DefaultArtifact artifact) throws ArtifactDescriptorException {
        ArtifactDescriptorResult artifactDescriptorResult = repositorySystem.readArtifactDescriptor(session,
            new ArtifactDescriptorRequest(artifact, MavenResolver.getRepositories(), null));
        return artifactDescriptorResult.getManagedDependencies().stream();
    }
}
