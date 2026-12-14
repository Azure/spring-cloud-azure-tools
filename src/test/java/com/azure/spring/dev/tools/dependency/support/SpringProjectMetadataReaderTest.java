package com.azure.spring.dev.tools.dependency.support;

import com.azure.spring.dev.tools.dependency.metadata.spring.ReleaseStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "debug=false")
class SpringProjectMetadataReaderTest {
    @Test
    void readsReleaseMetadataThroughTheConfiguredClient(@Autowired SpringProjectMetadataReader reader) {
        assertTrue(reader.getCurrentVersion(ReleaseStatus.GENERAL_AVAILABILITY).isPresent());
    }

}
