package cn.gitee.zhousproudphoenix.techblog.infra.file.service.impl;

import cn.gitee.zhousproudphoenix.techblog.common.utils.FileUtils;
import cn.gitee.zhousproudphoenix.techblog.infra.file.service.OssService;
import cn.xuyanwu.spring.file.storage.FileInfo;
import cn.xuyanwu.spring.file.storage.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class OssServiceImpl implements OssService {
    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private Environment environment;

    /**
     * 上传文件
     * @param file  文件
     * @return      文件的公网地址
     */
    @Override
    public String uploadFile(MultipartFile file) {
        String baseUrl = environment.getProperty("cdn.image.url");
        String path = environment.getProperty("spring.file-storage.aliyun-oss[0].base-path");
        String filePath = FileUtils.generateUniqueFileName();
        FileInfo fileInfo = fileStorageService.of(file)
                .setPath(filePath)  // 保存到相对路径下
                .upload();          // 将文件上传到对应地方
        String url = fileInfo.getUrl();
        int lastIndex = url.lastIndexOf("/");
        String fileName = url.substring(lastIndex + 1);
        log.info("url: {}", fileInfo.getUrl());
        log.info("fileName: {}", fileName);
        log.info("resUrl: {}", baseUrl + path + filePath + fileName);
        return baseUrl + path + filePath + fileName;
    }
}
