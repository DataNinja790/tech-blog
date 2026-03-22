package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.TagDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.service.TagService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.TagVO;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/tag")
@Slf4j
public class TagController {

    @Autowired
    private TagService tagService;

    /**
     * 查询所有标签和文章数量
     * @return
     */
    @GetMapping("/list")
    public Result<List<TagVO>> listAllTags() {
        log.info("查询所有标签");
        List<TagDTO> tagDTOList = tagService.listAllTags();
        log.info("标签查询完毕");
        List<TagVO> tagVOList = new ArrayList<>();
        for (TagDTO tagDTO : tagDTOList) {
            TagVO tagVO = new TagVO();
            BeanUtils.copyProperties(tagDTO, tagVO);
            tagVOList.add(tagVO);
        }
        log.info("标签封装完毕并返回");
        return Result.success(tagVOList);
    }

}
