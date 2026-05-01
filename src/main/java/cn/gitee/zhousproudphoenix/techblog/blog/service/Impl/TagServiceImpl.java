package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.TagDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.TagMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.TagService;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.TagEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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

}
