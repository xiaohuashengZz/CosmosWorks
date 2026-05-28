package com.cosmosworks.langchain.rag;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class VectorStoreConfig {

    @Value("${langchain4j.rag.vector-store-type:REDIS}")
    private String vectorStoreType;

    @Value("${langchain4j.rag.embedding-model:}")
    private String embeddingModel;

    public String getVectorStoreType() {
        return vectorStoreType;
    }

    public String getEmbeddingModel() {
        return embeddingModel;
    }

    public boolean isRedisVector() {
        return "REDIS".equalsIgnoreCase(vectorStoreType);
    }

    public boolean isMilvus() {
        return "MILVUS".equalsIgnoreCase(vectorStoreType);
    }
}