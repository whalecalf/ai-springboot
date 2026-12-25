package com.example.ai.controller;

import com.example.ai.DTO.response.FileUploadResultDTO;
import com.example.ai.common.Result;
import com.example.ai.service.FileUploadService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传接口
 */
@RestController
@RequestMapping("/api/file")
public class FileUploadController {

    @Resource
    private FileUploadService fileUploadService;

    /**
     * 图片上传
     *
     * @param file       图片文件（multipart/form-data，字段名 file）
     * @param businessId 业务标识（可选，用于目录隔离）
     * @return 上传结果（filePath 相对路径 + url 完整外链）
     */
    @PostMapping("/upload")
    public Result<FileUploadResultDTO> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(value = "businessId", required = false) String businessId) {
        FileUploadResultDTO result = fileUploadService.uploadImage(file, businessId);
        return Result.ok(result);
    }
}
