package com.museum.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.museum.entity.SensorData;
import com.museum.entity.SensorHistoryData;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.PostConstruct;

@Slf4j
@Service
public class MqttService {
    @Autowired
    private MqttClient mqttClient;

    @Autowired
    private SensorDataService sensorDataService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AlertService alertService;

    @Autowired
    private SensorHistoryService sensorHistoryService;

    @PostConstruct
    public void init() {
        // 启动时自动订阅所有传感器主题
        subscribe("sensors/#");
    }

    // 发布传感器数据
    public void publishSensorData(String topic, SensorData sensorData) {
        try {
            String message = objectMapper.writeValueAsString(sensorData);
            MqttMessage mqttMessage = new MqttMessage(message.getBytes());
            mqttMessage.setQos(1);
            mqttClient.publish(topic, mqttMessage);
            log.info("Published message: {} to topic: {}", message, topic);
        } catch (Exception e) {
            log.error("Error publishing message", e);
        }
    }

    // 订阅主题
    public void subscribe(String topic) {
        try {
            mqttClient.subscribe(topic, (t, msg) -> {
                String payload = new String(msg.getPayload());
                log.info("Received message: {} from topic: {}", payload, t);
                try {
                    // 将接收到的消息转换为传感器数据
                    SensorData receivedData = objectMapper.readValue(payload, SensorData.class);

                    SensorData currentData = sensorDataService.getSensorById(receivedData.getId());

                    if (currentData != null) {
                        // 更新现有记录
                        currentData.setDataValue(receivedData.getDataValue());
                        currentData.setTimestamp(receivedData.getTimestamp());
                        SensorData updatedData = sensorDataService.updateSensorData(currentData);

                        // 保存历史记录
                        saveHistoryData(updatedData);

                        // 检查告警规则
                        alertService.checkAlertRules(updatedData);
                    } else {
                        // 如果没有找到现有记录，创建新记录
                        SensorData newData = sensorDataService.addSensorData(receivedData);

                        // 保存历史记录
                        saveHistoryData(newData);

                        // 检查告警规则
                        alertService.checkAlertRules(newData);
                    }
                } catch (Exception e) {
                    log.error("Error processing message", e);
                }
            });
            log.info("Subscribed to topic: {}", topic);
        } catch (MqttException e) {
            log.error("Error subscribing to topic", e);
        }
    }

    // 保存历史数据
    private void saveHistoryData(SensorData sensorData) {
        SensorHistoryData historyData = new SensorHistoryData();
        historyData.setSensorId(sensorData.getId().toString());
        historyData.setTimestamp(sensorData.getTimestamp());
        historyData.setValue(sensorData.getDataValue());
        sensorHistoryService.saveHistoryData(historyData);
    }
}