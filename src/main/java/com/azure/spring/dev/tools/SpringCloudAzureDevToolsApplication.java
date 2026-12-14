package com.azure.spring.dev.tools;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.DefaultUriBuilderFactory;

@SpringBootApplication
public class SpringCloudAzureDevToolsApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringCloudAzureDevToolsApplication.class, args);
	}

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        DefaultUriBuilderFactory uriBuilderFactory = new DefaultUriBuilderFactory();
        uriBuilderFactory.setEncodingMode(DefaultUriBuilderFactory.EncodingMode.URI_COMPONENT);
        return builder.uriBuilderFactory(uriBuilderFactory).build();
    }
}
