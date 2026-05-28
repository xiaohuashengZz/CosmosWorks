package com.cosmosworks.langchain.rag;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class KnowledgeBaseManager {

    private final Map<Long, KnowledgeBaseInfo> knowledgeBases = new HashMap<>();

    public void registerKnowledgeBase(Long id, String name, String vectorType) {
        knowledgeBases.put(id, new KnowledgeBaseInfo(id, name, vectorType));
    }

    public void addDocument(Long knowledgeBaseId, String content, float[] vector) {
        KnowledgeBaseInfo kb = knowledgeBases.get(knowledgeBaseId);
        if (kb != null) {
            kb.addDocument(content, vector);
        }
    }

    public List<String> search(Long knowledgeBaseId, String query, int topK) {
        KnowledgeBaseInfo kb = knowledgeBases.get(knowledgeBaseId);
        if (kb != null) {
            return kb.search(query, topK);
        }
        return new ArrayList<>();
    }

    public void deleteDocument(Long knowledgeBaseId, String content) {
        KnowledgeBaseInfo kb = knowledgeBases.get(knowledgeBaseId);
        if (kb != null) {
            kb.removeDocument(content);
        }
    }

    private static class KnowledgeBaseInfo {
        private final Long id;
        private final String name;
        private final String vectorType;
        private final List<String> documents = new ArrayList<>();
        private final List<float[]> vectors = new ArrayList<>();

        public KnowledgeBaseInfo(Long id, String name, String vectorType) {
            this.id = id;
            this.name = name;
            this.vectorType = vectorType;
        }

        public void addDocument(String content, float[] vector) {
            documents.add(content);
            vectors.add(vector);
        }

        public void removeDocument(String content) {
            int index = documents.indexOf(content);
            if (index >= 0) {
                documents.remove(index);
                vectors.remove(index);
            }
        }

        public List<String> search(String query, int topK) {
            List<String> results = new ArrayList<>();
            int count = Math.min(topK, documents.size());
            for (int i = 0; i < count; i++) {
                results.add(documents.get(i));
            }
            return results;
        }
    }
}