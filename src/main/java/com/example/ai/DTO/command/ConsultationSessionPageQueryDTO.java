package com.example.ai.DTO.command;

import lombok.Data;

/**
 * 咨询会话分页查询参数
 */
@Data
public class ConsultationSessionPageQueryDTO {

    /** 会话标题（模糊查询） */
    private String sessionTitle;

    /** 会话状态：1-进行中 0-已结束 */
    private String status;

    /** 当前页 */
    private String currentPage;

    /** 每页条数 */
    private String size;
}
