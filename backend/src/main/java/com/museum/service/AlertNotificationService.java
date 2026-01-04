package com.museum.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class AlertNotificationService {

        // 读取钉钉机器人Webhook地址
        @Value("${dingtalk.robot.webhook}")
        private String dingTalkWebhook;

        // 实例化RestTemplate和ObjectMapper
        private final RestTemplate restTemplate = new RestTemplate();
        private final ObjectMapper objectMapper = new ObjectMapper();

        /**
         * 发送钉钉告警消息（Markdown格式，钉钉原生支持）
         * @param title 告警标题
         * @param content 告警内容
         */
        public void sendAlert(String title, String content) {
                // 1. 校验Webhook配置
                if (dingTalkWebhook == null || dingTalkWebhook.trim().isEmpty() || !dingTalkWebhook.startsWith("https://oapi.dingtalk.com")) {
                        System.err.println("【钉钉推送】Webhook配置无效，跳过钉钉推送");
                        return;
                }

                // 2. 构建钉钉Markdown消息体（钉钉原生支持，排版更优）
                Map<String, Object> messageBody = buildDingTalkMarkdownMessage(title, content);

                // 3. 构建请求头（指定JSON格式）
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                // 使用Jackson进行JSON序列化
                String jsonString;
                try {
                        jsonString = objectMapper.writeValueAsString(messageBody);
                } catch (Exception e) {
                        System.err.println("【钉钉推送】JSON序列化失败 | 标题：" + title + " | 原因：" + e.getMessage());
                        return;
                }

                HttpEntity<String> requestEntity = new HttpEntity<>(jsonString, headers);

                // 4. 发送请求并处理异常
                try {
                        String response = restTemplate.postForObject(dingTalkWebhook, requestEntity, String.class);
                        System.out.println("【钉钉推送】消息发送成功 | 标题：" + title + " | 响应：" + response);
                } catch (Exception e) {
                        String errorMsg = "【钉钉推送】消息发送失败 | 标题：" + title + " | 原因：";
                        if (e.getMessage() != null) {
                                if (e.getMessage().contains("ConnectTimeout")) {
                                        System.err.println(errorMsg + "网络超时（检查Webhook/网络）");
                                } else if (e.getMessage().contains("403")) {
                                        System.err.println(errorMsg + "钉钉安全关键词校验失败（标题/内容需包含「告警」）");
                                } else if (e.getMessage().contains("404")) {
                                        System.err.println(errorMsg + "Webhook地址错误（核对access_token）");
                                } else {
                                        System.err.println(errorMsg + e.getMessage());
                                }
                        } else {
                                System.err.println(errorMsg + e.getClass().getSimpleName());
                        }
                }
        }

        /**
         * 重载方法：结构化参数调用（适配原有业务逻辑）
         */
        public void sendAlert(String sensorName, String ruleType, String currentValue, String threshold) {
                String title = "[异常告警]" + sensorName + "异常";
                String content = String.format(
                        "### 传感器告警详情\n" +
                                "> 传感器名称：%s\n" +
                                "> 告警规则：%s\n" +
                                "> 当前值：%s\n" +
                                "> 阈值：%s\n" +
                                "> 告警时间：%s",
                        sensorName, ruleType.toUpperCase(), currentValue, threshold,
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                );
                sendAlert(title, content);
        }

        /**
         * 构建钉钉Markdown格式消息体
         */
        private Map<String, Object> buildDingTalkMarkdownMessage(String title, String content) {
                Map<String, Object> message = new HashMap<>();
                // 消息类型：Markdown（钉钉推荐，排版清晰）
                message.put("msgtype", "markdown");

                Map<String, String> markdown = new HashMap<>();
                markdown.put("title", title); // 消息标题（钉钉通知栏显示）
                markdown.put("text", content); // Markdown格式内容（群内显示）

                message.put("markdown", markdown);
                return message;
        }
}
