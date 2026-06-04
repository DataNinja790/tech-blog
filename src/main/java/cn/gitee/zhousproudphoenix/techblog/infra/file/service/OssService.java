package cn.gitee.zhousproudphoenix.techblog.infra.file.service;

import org.springframework.web.multipart.MultipartFile;

public interface OssService {
    /**
     * 上传文件
     * @param file
     * @return
     */
    public String uploadFile(MultipartFile file);

}
