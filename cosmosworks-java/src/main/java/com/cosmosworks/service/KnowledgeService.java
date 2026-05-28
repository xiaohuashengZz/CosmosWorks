package com.cosmosworks.service;

import com.cosmosworks.dto.knowledge.*;
import com.cosmosworks.common.vo.PageResult;
import java.util.List;

public interface KnowledgeService {
    PageResult<KnowledgeVO> list(Integer pageNum, Integer pageSize);
    KnowledgeVO getById(Long id);
    void create(KnowledgeCreateDTO dto);
    void delete(Long id);
    void uploadDocument(Long id, java.io.File file);
    void deleteDocument(Long knowledgeId, Long docId);
    List<String> search(Long knowledgeId, KnowledgeSearchDTO dto);
}