package cn.gitee.zhousproudphoenix.techblog.infra.file.service.impl;

import cn.gitee.zhousproudphoenix.techblog.common.utils.FileUtils;
import cn.gitee.zhousproudphoenix.techblog.infra.file.service.OssService;
import cn.xuyanwu.spring.file.storage.FileInfo;
import cn.xuyanwu.spring.file.storage.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class OssServiceImpl implements OssService {
    @Autowired
    private FileStorageService fileStorageService; // 注入实列

    /**
     * 上传文件
     * @param file
     * @return
     */
    @Override
    public String uploadFile(MultipartFile file) {
        String fileName = FileUtils.generateUniqueFileName();
        FileInfo fileInfo = fileStorageService.of(file)
                .setPath(fileName) // 保存到相对路径下
                .upload();  // 将文件上传到对应地方
        return fileInfo.getUrl();
    }
}
