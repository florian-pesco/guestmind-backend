package com.example.aiconcierge.configuration;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class SupabaseConfig {

    private final DataSource dataSource;

    public SupabaseConfig(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Bean
    public EmbeddingStore<TextSegment> tenantsEmbeddingStore() {
        // Now, we instantiate our custom subclass with the correct parameters.
        return new SharedDataSourcePgVectorEmbeddingStore(
                this.dataSource,    // The shared DataSource managed by Spring!
                "tenant_documents",  // The table name
                384,                 // The vector dimension

                // Index-related parameters
                true,                // useIndex: Set to true. You should have a vector index for performance.
                100,                 // indexListSize: The "lists" parameter for an IVFFlat index.
                // A good starting point. Adjust based on the number of vectors.
                // If your index already exists, this value is less critical.

                // Schema management parameters (development-time conveniences)
                false,               // createTable: Let JPA or a migration tool (Flyway/Liquibase) manage this.
                false,               // dropTableFirst: Definitely false for any non-test environment.

                // Metadata configuration
                null                 // metadataStorageConfig: Passing null tells the store to use the
                // default behavior, which is to look for a 'metadata' column
                // of type JSONB in the main 'tenant_documents' table.
        );
    }
}
