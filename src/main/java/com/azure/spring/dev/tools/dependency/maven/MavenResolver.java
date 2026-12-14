package com.azure.spring.dev.tools.dependency.maven;

import org.apache.maven.repository.supplier.RepositorySystemSupplier;
import org.apache.maven.repository.supplier.SessionBuilderSupplier;
import org.eclipse.aether.RepositorySystem;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.util.repository.SimpleArtifactDescriptorPolicy;
import org.springframework.beans.factory.InitializingBean;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public class MavenResolver implements InitializingBean, AutoCloseable {
    private static final RemoteRepository mavenCentral = new RemoteRepository.Builder("central", "default",
        "https://repo1.maven.org/maven2").build();

    private static final RemoteRepository springMilestones = new RemoteRepository.Builder("spring-milestones",
        "default", "https://repo.spring.io/milestone").build();

    private static final RemoteRepository springSnapshots = new RemoteRepository.Builder("spring-snapshots", "default",
        "https://repo.spring.io/snapshot").build();

    private static final List<RemoteRepository> repositories = Arrays.asList(mavenCentral, springMilestones,
        springSnapshots);

    private RepositorySystemSession.CloseableSession repositorySystemSession;

    private RepositorySystem repositorySystem;
    private final Path cacheLocation;

    public MavenResolver(Path cacheLocation) {
        this.cacheLocation = cacheLocation;

    }

    public static List<RemoteRepository> getRepositories(){
        return repositories;
    }

    @Override
    public void afterPropertiesSet() {
        this.repositorySystem = new RepositorySystemSupplier().get();
        this.repositorySystemSession = new SessionBuilderSupplier(repositorySystem).get()
            .withLocalRepositories(new LocalRepository(cacheLocation.toFile()))
            .setArtifactDescriptorPolicy(new SimpleArtifactDescriptorPolicy(false, false))
            .setRepositoryListener(new LoggingRepositoryEventListener())
            .build();
    }

    public RepositorySystem getRepositorySystem() {
        return repositorySystem;
    }


    public RepositorySystemSession getRepositorySystemSession() {
        return repositorySystemSession;
    }

    @Override
    public void close() {
        try {
            if (repositorySystemSession != null) {
                repositorySystemSession.close();
            }
        } finally {
            if (repositorySystem != null) {
                repositorySystem.shutdown();
            }
        }
    }
}
