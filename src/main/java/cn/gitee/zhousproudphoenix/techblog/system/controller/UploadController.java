package cn.gitee.zhousproudphoenix.techblog.system.controller;

import cn.gitee.zhousproudphoenix.techblog.common.exception.BusinessException;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import cn.gitee.zhousproudphoenix.techblog.common.utils.FileNamingUtils;
import cn.gitee.zhousproudphoenix.techblog.system.service.OssService;
import cn.xuyanwu.spring.file.storage.FileInfo;
import cn.xuyanwu.spring.file.storage.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.UploadConstant.UPLOAD_FAIL;

@RequestMapping("/api/oss")
@RestController
@Slf4j
public class UploadController {

    @Autowired
    private OssService ossService;

    /**
     * 上传文件，成功返回文件 url
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam MultipartFile file) {
        log.info("文件上传：{}", file.getOriginalFilename());
        // 上传文件
        String url = ossService.uploadFile(file);
        // 上传失败，抛业务异常
        if (url == null) {
            throw new BusinessException(UPLOAD_FAIL);
        }
        return Result.success(url);
    }

}
