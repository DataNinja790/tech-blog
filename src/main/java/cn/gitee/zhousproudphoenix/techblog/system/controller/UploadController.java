package cn.gitee.zhousproudphoenix.techblog.system.controller;

import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import cn.gitee.zhousproudphoenix.techblog.common.utils.FileNamingUtils;
import cn.xuyanwu.spring.file.storage.FileInfo;
import cn.xuyanwu.spring.file.storage.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.ResultCodeConstant.ERROR;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.UploadConstant.UPLOAD_FAIL;

@RestController
public class UploadController {

    @Autowired
    private FileStorageService fileStorageService; // 注入实列

    /**
     * 上传文件，成功返回文件 url
     */
    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file) {
        String fileName = FileNamingUtils.generateUniqueFileName();
        FileInfo fileInfo = fileStorageService.of(file)
                .setPath(fileName) // 保存到相对路径下
                .upload();  // 将文件上传到对应地方
        return fileInfo == null ? Result.error(ERROR, UPLOAD_FAIL) : Result.success(fileInfo.getUrl());
    }

}
