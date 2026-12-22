package com.example.ai.DTO.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 分页结果 DTO
 */
@Data
@Builder
public class PageResultDTO<T> {
    /** 总记录数 */
    private Long total;
    /** 当前页 */
    private Long currentPage;
    /** 每页条数 */
    private Long size;
    /** 数据列表 */
    private List<T> records;
}
