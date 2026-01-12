package com.aiinterviewer.notification.consumer;

import com.aiinterviewer.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.annotation.StreamListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * RocketMQ消息消费者
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationService notificationService;

    /**
     * 监听面试完成事件
     */
    @StreamListener("interview-completed")
    public void handleInterviewCompleted(InterviewCompletedMessage message) {
        log.info("收到面试完成事件: sessionId={}", message.getSessionId());
        notificationService.notifyInterviewCompleted(
                message.getUserId(),
                message.getSessionId(),
                message.getJobTitle()
        );
    }

    /**
     * 监听报告生成事件
     */
    @StreamListener("report-ready")
    public void handleReportReady(ReportReadyMessage message) {
        log.info("收到报告生成事件: sessionId={}, score={}", message.getSessionId(), message.getScore());
        notificationService.notifyReportReady(
                message.getUserId(),
                message.getSessionId(),
                message.getScore()
        );
    }

    /**
     * 面试完成消息
     */
    @lombok.Data
    public static class InterviewCompletedMessage {
        private Long userId;
        private String sessionId;
        private String jobTitle;
    }

    /**
     * 报告生成消息
     */
    @lombok.Data
    public static class ReportReadyMessage {
        private Long userId;
        private String sessionId;
        private Integer score;
    }
}
