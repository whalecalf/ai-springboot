package com.example.ai.DTO.response;

import lombok.Builder;
import lombok.Data;

/**
 * 图片上传结果
 */
@Data
@Builder
public class FileUploadResultDTO {

    /** 存储的 key（相对路径，前端用 fileBaseUrl + filePath 拼接完整地址） */
    private String filePath;

    /** 完整外链地址 */
    private String url;
}
