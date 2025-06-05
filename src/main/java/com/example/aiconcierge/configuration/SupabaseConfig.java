package com.example.aiconcierge.configuration;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "supabase")
public class SupabaseConfig {
    private String host;
    private String username;
    private String password;
    private String port;

    public String getPort() {
        return port;
    }

    public void setPort(String port) {
        this.port = port;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Bean
    public EmbeddingStore<TextSegment> tenantsEmbeddingStore() {
        return PgVectorEmbeddingStore.builder()
                .host(host)
                .port(Integer.valueOf(port))
                .database("postgres")
                .user(username)
                .password(password)
                .table("tenant_documents")
                .dimension(384)
                .build();
    }

}
