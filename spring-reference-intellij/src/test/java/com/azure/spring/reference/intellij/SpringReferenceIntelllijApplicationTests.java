package com.azure.spring.reference.intellij;

import com.azure.spring.reference.intellij.configurationProperties.ReferenceConfigurationProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.junit.jupiter.api.Assertions.assertFalse;

class SpringReferenceIntelllijApplicationTests {

	@Test
	void bindsReferenceConfiguration() {
		new ApplicationContextRunner()
			.withInitializer(new ConfigDataApplicationContextInitializer())
			.withUserConfiguration(SpringReferenceIntellijApplication.class)
			.run(context -> assertFalse(context.getBean(ReferenceConfigurationProperties.class).getServices().isEmpty()));
	}

}
