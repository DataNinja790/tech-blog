package cn.gitee.zhousproudphoenix.techblog.blog.service.impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.TagDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.TagMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.TagService;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.TagEntity;
import cn.gitee.zhousproudphoenix.techblog.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class TagServiceImpl implements TagService {
    @Autowired
    TagMapper tagMapper;

    /**
     * 查询所有标签和文章数量
     * @return
     */
    @Override
    public List<TagDTO> listAllTags() {
        // 查询所有标签
        List<TagEntity> tagEntityList = tagMapper.selectAllTags();
        log.info("全部标签数据库查询完毕：{}", tagEntityList.size());
        // 转换为DTO并返回
        List<TagDTO> tagDTOList = new ArrayList<>();
        for (TagEntity tagEntity : tagEntityList) {
            TagDTO tagDTO = TagDTO.builder()
                    .id(tagEntity.getId())
                    .tagName(tagEntity.getTagName())
                    .articleCount(tagEntity.getArticleCount())
                    .build();
            tagDTOList.add(tagDTO);
        }
        return tagDTOList;
    }

    /**
     * 根据文章id查询对应文章的标签
     * @param id
     * @return
     */
    @Override
    public List<TagDTO> listTagsByArticleId(Long id) {
        List<TagEntity> tagEntityList = tagMapper.selectByArticleId(id);

        // 转换为DTO并返回
        List<TagDTO> tagDTOList = new ArrayList<>();
        for (TagEntity tagEntity : tagEntityList) {
            TagDTO tagDTO = TagDTO.builder()
                    .id(tagEntity.getId())
                    .tagName(tagEntity.getTagName())
                    .articleCount(tagEntity.getArticleCount())
                    .build();
            tagDTOList.add(tagDTO);
        }
        return tagDTOList;
    }

    /**
     * 删除指定标签
     * @param id 标签id
     */
    @Override
    public void deleteTag(Long id) {
        tagMapper.deleteByTagId(id);
    }

    /**
     * 根据标签id修改标签名称
     * @param tagDTO 原来标签的信息
     */
    @Transactional(rollbackFor = BusinessException.class)
    @Override
    public void updateTag(TagDTO tagDTO) {
        // 如果以及有相同的标签名称了，直接抛名称重复的异常
        if (tagMapper.selectByTagNameCount(tagDTO.getTagName()) > 0) {
            throw new BusinessException("修改失败，标签名称已存在");
        }
        // 构造标签信息，修改标签信息
        TagEntity tagEntity = new TagEntity();
        tagEntity.setId(tagDTO.getId());
        tagEntity.setTagName(tagDTO.getTagName());
        tagEntity.setUpdateTime(LocalDateTime.now());
        tagMapper.updateByTagId(tagEntity);
    }

    /**
     * 添加标签
     * @param tagName 标签名称
     */
    @Transactional(rollbackFor = BusinessException.class)
    @Override
    public void addTag(String tagName) {
        // 如果以及有相同的标签名称了，直接抛名称重复的异常
        if (tagMapper.selectByTagNameCount(tagName) > 0) {
            throw new BusinessException("添加失败，标签名称已存在");
        }
        TagEntity tagEntity = new TagEntity();
        tagEntity.setTagName(tagName);
        tagEntity.setCreateTime(LocalDateTime.now());
        tagEntity.setUpdateTime(LocalDateTime.now());
        tagMapper.insertTag(tagEntity);
    }
}
