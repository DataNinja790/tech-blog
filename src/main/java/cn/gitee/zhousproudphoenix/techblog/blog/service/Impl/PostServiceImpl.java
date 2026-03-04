package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.PostDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.PostPageQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.entity.PostEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.PostMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.PostTagsMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.TagMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.PostService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.PageResult;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.PostVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.PostConstant.ARTICLE_STATUS_PUBLISHED;

@Service
public class PostServiceImpl implements PostService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostTagsMapper postTagsMapper;

    @Autowired
    private TagMapper tagMapper;

    /**
     * 保存文章
     * @param postDTO
     * @return 文章id
     */
    @Override
    public Integer savePost(PostDTO postDTO) {
        PostEntity postEntity = new PostEntity();
        BeanUtils.copyProperties(postDTO, postEntity);
        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();
        // 如果是发布，则设置发布时间
        if (postEntity.getStatus().equals(ARTICLE_STATUS_PUBLISHED)) {
            postEntity.setPublishedTime(now);
        }
        // 设置修改时间
        postEntity.setUpdateTime(now);
        // 返回的修改
        Integer id = 0;
        if (postEntity.getId() == null) {
            // 设置创建时间
            postEntity.setCreateTime(now);
            // 新增文章
            postMapper.insertPost(postEntity);
        } else {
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

    /**
     * 发布文章
     * @param postDTO
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void publishPost(PostDTO postDTO) {
        Integer copyId = null;
        // 设置为发布状态
        postDTO.setStatus(ARTICLE_STATUS_PUBLISHED);
        if (postDTO.getOriginalId() != null) {
            copyId = postDTO.getId();
            // 当前发布的是已发布文章的副本，则将副本的内容覆盖原来已发布的文章
            postDTO.setId(postDTO.getOriginalId());
            // 删除原来已发布文章的标签
            postTagsMapper.deletePostTags(postDTO.getId());
            // 减少标签所对应文章数量的个数
            tagMapper.updateDecrementPostCount(postDTO.getTags());
        }
        // 保存文章
        int id = savePost(postDTO);
        if (postDTO.getId() == null) {
            postDTO.setId(id);
        }
        // 保存文章的标签
        postTagsMapper.insertPostTags(postDTO.getId(), postDTO.getTags());
        // 增加标签所对应文章数量的个数
        tagMapper.updateIncrementPostCount(postDTO.getTags());
        // 判断是否是副本，如果是删除副本
        if (copyId != null) {
            postMapper.deletePost(copyId);
        }
    }

    /**
     * 分页查询文章，条件：标题，标签
     * @param query
     * @return
     */
    @Override
    public PageResult<PostVO> pageList(PostPageQuery query) {
        // 设置分页查询
        PageHelper.startPage(query.getPage(), query.getPageSize());

        // 查询指定条件的文章
        List<PostVO> postList = postMapper.selectByTitleAndTags(query);

        // 转换数据为分页数据
        Page<PostVO> page = (Page<PostVO>) postList;

        // 封装结果
        return new PageResult<>(postList, page.getTotal());
    }

}
