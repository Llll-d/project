package com.museum.config;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
//配置和创建 MQTT客户端实例
@Configuration
public class MqttConfig {
    @Value("${mqtt.broker.url}")
    private String brokerUrl;

    @Value("${mqtt.client.id}")
    private String clientId;

    @Value("${mqtt.username}")//从 application.yml 读取配置
    private String username;

    @Value("${mqtt.password}")
    private String password;

    @Bean
    public MqttClient mqttClient() throws MqttException {
        MqttClient client = new MqttClient(brokerUrl, clientId);
        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(true);//设置是否清除会话
        options.setUserName(username);
        options.setPassword(password.toCharArray());
        try {
            client.connect(options);
        } catch (MqttException e) {
            System.err.println("MQTT 连接失败，错误信息: " + e.getMessage());
            e.printStackTrace(); // 打印详细的堆栈信息，便于排查具体的出错位置
            throw e; // 继续向上抛出异常，保持原有异常处理流程
        }
        return client;
    }
}