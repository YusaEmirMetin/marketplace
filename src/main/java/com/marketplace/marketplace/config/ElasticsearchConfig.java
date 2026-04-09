package com.marketplace.marketplace.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;

@Configuration
public class ElasticsearchConfig extends ElasticsearchConfiguration {

    @Override
    public ClientConfiguration clientConfiguration() {
        return ClientConfiguration.builder()
                .connectedTo("localhost:9200")
                .withHeaders(() -> {
                    org.springframework.data.elasticsearch.support.HttpHeaders headers = new org.springframework.data.elasticsearch.support.HttpHeaders();
                    // ES 8.x Sunucusuyla 9.x Client Uyumu (Media Type 500 hatasını çözer)
                    headers.add("Accept", "application/vnd.elasticsearch+json;compatible-with=8");
                    headers.add("Content-Type", "application/vnd.elasticsearch+json;compatible-with=8");
                    return headers;
                })
                .build();
    }
}
