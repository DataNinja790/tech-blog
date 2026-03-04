package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.mapper.TagMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.TagService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.TagVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TagServiceImpl implements TagService {

    @Autowired
    TagMapper tagMapper;

    /**
     * 查询所有标签和文章数量
     * @return
     */
    @Override
    public List<TagVO> listAllTags() {
        return tagMapper.selectAllTags();
    }

}
