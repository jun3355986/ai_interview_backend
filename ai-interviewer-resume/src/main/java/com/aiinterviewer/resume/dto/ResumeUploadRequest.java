package com.aiinterviewer.resume.dto;

import lombok.Data;

import java.util.List;

/**
 * 简历上传请求
 */
@Data
public class ResumeUploadRequest {

    /**
     * 文件名 (可选, 用于重命名)
     */
    private String fileName;

    /**
     * 是否设为默认简历
     */
    private Boolean setAsDefault;

    /**
     * 标签列表
     */
    private List<String> tags;

    /**
     * 备注
     */
    private String remark;
}
