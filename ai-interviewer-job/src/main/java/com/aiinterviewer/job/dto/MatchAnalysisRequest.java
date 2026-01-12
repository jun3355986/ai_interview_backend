package com.aiinterviewer.job.dto;

import lombok.Data;

import java.util.List;

/**
 * 职位-简历匹配度分析请求
 */
@Data
public class MatchAnalysisRequest {

    /**
     * 简历ID
     */
    private Long resumeId;

    /**
     * 职位ID
     */
    private Long jobId;

    /**
     * 简历解析内容
     */
    private String resumeContent;
}
