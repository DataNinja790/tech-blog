package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.SavePostDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.entity.PostEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.PostMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.AdminService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.PostVO;
import cn.gitee.zhousproudphoenix.techblog.common.constant.PostConstant;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.PostConstant.ARTICLE_STATUS_PUBLISHED;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.PostConstant.ARTICLE_STATUS_UNPUBLISHED;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private PostMapper postMapper;

    /**
     * 保存文章
     * @param savePostDTO
     * @return 文章id
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer savePost(SavePostDTO savePostDTO) {
        PostEntity postEntity = new PostEntity();
        BeanUtils.copyProperties(savePostDTO, postEntity);
        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();
        // 设置修改时间
        postEntity.setUpdateTime(now);
        // 返回的修改
        Integer id = 0;
        if (postEntity.getId() == null) {
            // 首次保存该文章
            // 如果是发布状态，则设置发布时间
            if (postEntity.getStatus().equals(ARTICLE_STATUS_PUBLISHED)) {
                postEntity.setPublishedTime(now);
            }
            // 设置创建时间
            postEntity.setCreateTime(now);
            // 保存文章
            postMapper.savePost(postEntity);
        } else {
            // 修改该文章
            // 数据库中该文章是未发布状态，此次保存是发布状态，所以更新发布时间
            if (postMapper.selectStatusById(postEntity.getId()).equals(ARTICLE_STATUS_UNPUBLISHED) &&
                    postEntity.getStatus().equals(ARTICLE_STATUS_PUBLISHED)) {
                postEntity.setPublishedTime(now);
            }
            // 修改文章信息
            postMapper.updatePost(postEntity);
        }
        id = postEntity.getId();
        return id;
    }

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    @Override
    public PostVO getPost(Integer id) {
        return postMapper.getPost(id);
    }
}
