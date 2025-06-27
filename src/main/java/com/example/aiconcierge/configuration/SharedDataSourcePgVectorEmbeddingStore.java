package com.example.aiconcierge.configuration;

import dev.langchain4j.store.embedding.pgvector.MetadataStorageConfig;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import javax.sql.DataSource;

/**
 * A simple subclass of PgVectorEmbeddingStore that exposes the protected constructor
 * as public. This allows us to instantiate it with a shared, existing DataSource
 * managed by Spring Boot, avoiding the creation of a new, separate connection pool.
 * This version matches the constructor signature from langchain4j version ~0.27.0 and later.
 */
public class SharedDataSourcePgVectorEmbeddingStore extends PgVectorEmbeddingStore {

    public SharedDataSourcePgVectorEmbeddingStore(
            DataSource datasource,
            String table,
            Integer dimension,
            Boolean useIndex,
            Integer indexListSize,
            Boolean createTable,
            Boolean dropTableFirst,
            MetadataStorageConfig metadataStorageConfig
    ) {
        // This 'super()' call now perfectly matches the protected constructor.
        super(datasource, table, dimension, useIndex, indexListSize, createTable, dropTableFirst, metadataStorageConfig);
    }
}
