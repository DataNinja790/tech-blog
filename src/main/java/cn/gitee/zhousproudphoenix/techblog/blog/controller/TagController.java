package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.TagDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.param.tag.TagParam;
import cn.gitee.zhousproudphoenix.techblog.blog.service.TagService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.TagVO;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
     * @return  标签信息列表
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

    /**
     * 删除指定标签
     * @param id    标签id
     * @return      无
     */
    @DeleteMapping("/{id}")
    public Result<Object> deleteTag(@PathVariable Long id) {
        log.info("删除id为 {} 的标签", id);
        tagService.deleteTag(id);
        return Result.success();
    }

    /**
     * 根据标签id修改标签名称
     * @param tagParam  原来标签的信息
     * @return          无
     */
    @PutMapping
    public Result<Object> updateTag(@RequestBody TagParam tagParam) {
        TagDTO tagDTO = TagDTO.builder()
                .id(tagParam.getId())
                .tagName(tagParam.getTagName())
                .build();
        tagService.updateTag(tagDTO);
        return Result.success();
    }

    /**
     * 添加标签
     * @param tagName 标签名称
     * @return        无
     */
    @PostMapping
    public Result<Object> addTag(@RequestBody String tagName) {
        log.info("添加标签：{}", tagName);
        tagService.addTag(tagName);
        return Result.success();
    }
}
