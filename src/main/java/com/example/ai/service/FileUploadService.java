package com.example.ai.service;

import com.example.ai.config.QiniuConfig;
import com.example.ai.DTO.response.FileUploadResultDTO;
import com.example.ai.common.ResultCode;
import com.example.ai.exception.BusinessException;
import com.qiniu.http.Response;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import com.qiniu.util.StringMap;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * 文件上传服务
 */
@Service
public class FileUploadService {

    /** 允许上传的图片类型 */
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp", "image/bmp", "image/svg+xml");

    /** 图片大小上限：5MB */
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024L;

    @Resource
    private QiniuConfig qiniuConfig;

    @Resource
    private Auth qiniuAuth;

    @Resource
    private UploadManager qiniuUploadManager;

    /**
     * 上传图片到七牛云
     *
     * @param file       图片文件
     * @param businessId 业务标识（用于目录隔离，前端传入）
     * @return 上传结果（key + 完整外链）
     */
    public FileUploadResultDTO uploadImage(MultipartFile file, String businessId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        // 类型校验
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new BusinessException(ResultCode.FILE_TYPE_NOT_SUPPORTED.getCode(),
                    ResultCode.FILE_TYPE_NOT_SUPPORTED.getMsg(), null);
        }
        // 大小校验
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException(ResultCode.FILE_SIZE_EXCEEDED.getCode(),
                    ResultCode.FILE_SIZE_EXCEEDED.getMsg(), null);
        }

        // 生成存储 key：{目录}/{yyyyMMdd}/{uuid}.{后缀}
        String originalName = file.getOriginalFilename();
        String ext = extractExtension(originalName, contentType);
        String key = buildKey(businessId, ext);

        // 上传
        try {
            String uploadToken = qiniuAuth.uploadToken(qiniuConfig.getBucket(), key, 3600,
                    new StringMap().put("insertOnly", 1));
            Response response = qiniuUploadManager.put(file.getInputStream(), key, uploadToken, null, contentType);
            if (!response.isOK()) {
                throw new BusinessException(ResultCode.FILE_UPLOAD_FAILED.getCode(),
                        ResultCode.FILE_UPLOAD_FAILED.getMsg() + "：" + response.error, null);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            // 打印完整异常，便于定位；对外只返回通用提示
            e.printStackTrace();
            String detail = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAILED.getCode(),
                    ResultCode.FILE_UPLOAD_FAILED.getMsg() + "：" + detail, null);
        }

        String domain = trimTrailingSlash(qiniuConfig.getDomain());
        return FileUploadResultDTO.builder()
                .filePath(key)
                .url(domain + "/" + key)
                .build();
    }

    /**
     * 生成存储 key
     */
    private String buildKey(String businessId, String ext) {
        String dir = (businessId == null || businessId.isBlank()) ? "common" : businessId.trim();
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return String.format("%s/%s/%s.%s", dir, date, uuid, ext);
    }

    /**
     * 提取文件扩展名（优先取原文件名，其次按 contentType 推断）
     */
    private String extractExtension(String originalName, String contentType) {
        if (originalName != null && originalName.contains(".")) {
            String ext = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
            if (!ext.isBlank()) {
                return ext;
            }
        }
        if ("image/svg+xml".equalsIgnoreCase(contentType)) {
            return "svg";
        }
        return contentType.substring(contentType.lastIndexOf('/') + 1);
    }

    private String trimTrailingSlash(String s) {
        if (s == null) {
            return "";
        }
        return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
    }
}
