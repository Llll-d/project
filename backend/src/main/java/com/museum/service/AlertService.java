package com.museum.service;

import com.museum.entity.AlertRule;
import com.museum.entity.AlertRecord;
import com.museum.entity.SensorData;
import com.museum.repository.AlertRuleRepository;
import com.museum.repository.AlertRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertService {
    @Autowired
    private AlertRuleRepository alertRuleRepository;

    @Autowired
    private AlertRecordRepository alertRecordRepository;

    // 新增：注入告警通知服务
    @Autowired
    private AlertNotificationService notificationService;
    // 检查传感器数据是否触发告警规则
    public void checkAlertRules(SensorData sensorData) {
        // 获取该传感器的所有告警规则
        List<AlertRule> rules = alertRuleRepository.findBySensorId(sensorData.getId().toString());

        for (AlertRule rule : rules) {
            boolean isTriggered = false;

            // 根据条件类型检查是否触发告警
            switch (rule.getConditionType().toLowerCase()) {
                case "above":
                    isTriggered = sensorData.getDataValue().compareTo(rule.getThreshold()) > 0;
                    break;
                case "below":
                    isTriggered = sensorData.getDataValue().compareTo(rule.getThreshold()) < 0;
                    break;
                case "equal":
                    isTriggered = sensorData.getDataValue().compareTo(rule.getThreshold()) == 0;
                    break;
            }

            // 如果触发告警，创建告警记录
            if (isTriggered) {
                AlertRecord record = new AlertRecord();
                record.setAlertRuleId(rule.getId());
                record.setSensorId(sensorData.getId().toString());
                record.setTriggeredAt(LocalDateTime.now());

                // 格式化告警消息
                String formattedMessage = rule.getAlertMessage()
                        .replace("{value}", sensorData.getDataValue().toString())
                        .replace("{threshold}", rule.getThreshold().toString());

                record.setAlertMessage(formattedMessage);

                alertRecordRepository.save(record);

                sendWechatAlert(sensorData, rule, formattedMessage);
            }
        }
    }

    // 新增：封装微信告警推送逻辑（便于维护）
    private void sendWechatAlert(SensorData sensorData, AlertRule rule, String formattedMessage) {
        try {
            // 构造告警标题（简洁醒目，适配微信推送）
            String alertTitle = String.format("【异常告警】%s异常", sensorData.getSensorName());

            // 构造告警详情（Markdown格式，提升可读性）
            String alertContent = String.format(
                    "### 异常告警详情\n" +  // 标题用###，换行后加空格
                            "  ★ 机器名称：%s\n" +   // \n后加2个空格
                            "  🔍 告警规则：%s\n" +
                            "  📊 当前值：%s\n" +
                            "  ⚠️ 超过阈值：%s\n" +
                            "  📝 告警说明：%s\n" +
                            "  🕒 告警时间：%s",
                    sensorData.getSensorName(),
                    rule.getConditionType().toUpperCase() + " " + rule.getThreshold(),
                    sensorData.getDataValue(),
                    rule.getThreshold(),
                    formattedMessage,
                    LocalDateTime.now().toString().replace("T", " ")
            );

            // 调用告警通知服务发送微信推送
            notificationService.sendAlert(alertTitle, alertContent);
            System.out.println("钉钉告警推送成功：" + alertTitle);
        } catch (Exception e) {
            // 异常捕获，避免推送失败影响核心告警逻辑
            System.err.println("钉钉告警推送失败：" + e.getMessage());
        }
    }
}