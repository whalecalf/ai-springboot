package com.example.ai.config;

import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 七牛云对象存储配置
 */
@Configuration
public class QiniuConfig {

    /** 访问密钥 AccessKey */
    @Value("${qiniu.access-key:}")
    private String accessKey;

    /** 私有密钥 SecretKey */
    @Value("${qiniu.secret-key:}")
    private String secretKey;

    /** 存储空间名称 */
    @Value("${qiniu.bucket:}")
    private String bucket;

    /** 外链域名 */
    @Value("${qiniu.domain:}")
    private String domain;

    /**
     * 七牛云鉴权对象
     */
    @Bean
    public Auth qiniuAuth() {
        return Auth.create(accessKey, secretKey);
    }

    /**
     * 上传管理器（使用华东机房，其余区域请按需调整）
     */
    @Bean
    public UploadManager qiniuUploadManager() {
        com.qiniu.storage.Configuration cfg = new com.qiniu.storage.Configuration(Region.region2());
        return new UploadManager(cfg);
    }

    public String getBucket() {
        return bucket;
    }

    public String getDomain() {
        return domain;
    }
}
