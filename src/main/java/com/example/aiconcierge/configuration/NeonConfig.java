package com.example.aiconcierge.configuration;

import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NeonConfig {

    @Value("${spring.datasource.url}")
    private String jdbcUrl;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Bean
    public EmbeddingStore embeddingStore() {
        // Example Neon JDBC: jdbc:postgresql://ep-red-123456.eu-central-1.aws.neon.tech/neondb
        String withoutPrefix = jdbcUrl.replace("jdbc:postgresql://", "");
        String hostAndDb = withoutPrefix.split("/", 2)[0];  // "ep-xxx.eu-central-1.aws.neon.tech"
        String database = withoutPrefix.split("/", 2)[1];   // "neondb"

        String host = hostAndDb;  // Neon usually doesn’t specify a port → default 5432

        return PgVectorEmbeddingStore.builder()
                .host(host)
                .port(5432)                // Neon default
                .database(database)
                .user(username)
                .password(password)
                .dimension(384)            // match your embeddings
                .table("tenant_documents")       // adjust to your actual table
                .build();
    }
}
