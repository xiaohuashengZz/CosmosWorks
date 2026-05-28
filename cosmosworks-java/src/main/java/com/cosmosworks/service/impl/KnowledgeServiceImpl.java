package com.cosmosworks.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosmosworks.common.constant.StatusConstants;
import com.cosmosworks.common.exception.BusinessException;
import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.dto.knowledge.*;
import com.cosmosworks.entity.KnowledgeBase;
import com.cosmosworks.mapper.KnowledgeBaseMapper;
import com.cosmosworks.service.KnowledgeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class KnowledgeServiceImpl implements KnowledgeService {

    private final KnowledgeBaseMapper knowledgeBaseMapper;

    public KnowledgeServiceImpl(KnowledgeBaseMapper knowledgeBaseMapper) {
        this.knowledgeBaseMapper = knowledgeBaseMapper;
    }

    @Override
    public PageResult<KnowledgeVO> list(Integer pageNum, Integer pageSize) {
        Page<KnowledgeBase> page = new Page<>(pageNum, pageSize);
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<KnowledgeBase> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        Page<KnowledgeBase> result = knowledgeBaseMapper.selectPage(page, wrapper);

        List<KnowledgeVO> records = new ArrayList<>();
        for (KnowledgeBase kb : result.getRecords()) {
            records.add(convertToVO(kb));
        }

        return PageResult.of(result.getTotal(), records, (long) pageNum, (long) pageSize);
    }

    @Override
    public KnowledgeVO getById(Long id) {
        KnowledgeBase kb = knowledgeBaseMapper.selectById(id);
        if (kb == null) {
            throw new BusinessException("知识库不存在");
        }
        return convertToVO(kb);
    }

    @Override
    @Transactional
    public void create(KnowledgeCreateDTO dto) {
        KnowledgeBase kb = new KnowledgeBase();
        kb.setName(dto.getName());
        kb.setDescription(dto.getDescription());
        kb.setVectorType(dto.getVectorType() != null ? dto.getVectorType() : "REDIS");
        kb.setFileCount(0);
        kb.setStatus(StatusConstants.ENABLED);
        knowledgeBaseMapper.insert(kb);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        knowledgeBaseMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void uploadDocument(Long id, java.io.File file) {
        KnowledgeBase kb = knowledgeBaseMapper.selectById(id);
        if (kb == null) {
            throw new BusinessException("知识库不存在");
        }
        kb.setFileCount(kb.getFileCount() + 1);
        knowledgeBaseMapper.updateById(kb);
    }

    @Override
    @Transactional
    public void deleteDocument(Long knowledgeId, Long docId) {
        KnowledgeBase kb = knowledgeBaseMapper.selectById(knowledgeId);
        if (kb == null) {
            throw new BusinessException("知识库不存在");
        }
        if (kb.getFileCount() > 0) {
            kb.setFileCount(kb.getFileCount() - 1);
            knowledgeBaseMapper.updateById(kb);
        }
    }

    @Override
    public List<String> search(Long knowledgeId, KnowledgeSearchDTO dto) {
        return new ArrayList<>();
    }

    private KnowledgeVO convertToVO(KnowledgeBase kb) {
        KnowledgeVO vo = new KnowledgeVO();
        vo.setId(kb.getId());
        vo.setName(kb.getName());
        vo.setDescription(kb.getDescription());
        vo.setVectorType(kb.getVectorType());
        vo.setFileCount(kb.getFileCount());
        vo.setStatus(kb.getStatus());
        vo.setCreateTime(kb.getCreateTime());
        return vo;
    }
}