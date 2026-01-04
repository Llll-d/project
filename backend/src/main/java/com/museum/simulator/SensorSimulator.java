package com.museum.simulator;

import com.museum.entity.SensorData;
import com.museum.service.MqttService;
import com.museum.service.SensorDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Random;
import java.time.LocalDateTime;

@Slf4j
@Component
@EnableScheduling
public class SensorSimulator {
    @Autowired
    private MqttService mqttService;

    @Autowired
    private SensorDataService sensorDataService;

    private final Random random = new Random();

    // 定义温湿度的合理范围
    private static final double MIN_TEMPERATURE = 12.0;
    private static final double MAX_TEMPERATURE = 26.0;
    private static final double MIN_HUMIDITY = 40.0;
    private static final double MAX_HUMIDITY = 65.0;

    // 每5秒随机选择一个传感器进行模拟
    @Scheduled(fixedRate = 5000)
    public void simulateSensorData() {
        // 获取所有传感器
        List<SensorData> allSensors = sensorDataService.findAllSensors();
        if (allSensors.isEmpty()) {
            log.warn("No sensors found in database");
            return;
        }

        // 随机选择一个传感器
        SensorData selectedSensor = allSensors.get(random.nextInt(allSensors.size()));

        // 创建模拟数据
        SensorData simulatedData = new SensorData();
        simulatedData.setId(selectedSensor.getId());
        simulatedData.setDeviceId(selectedSensor.getDeviceId());
        simulatedData.setSensorName(selectedSensor.getSensorName());
        simulatedData.setDataType(selectedSensor.getDataType());
        simulatedData.setTimestamp(LocalDateTime.now());

        // 生成合理范围内的随机值
        BigDecimal randomValue = generateRandomValue(
                selectedSensor.getDataType(),
                selectedSensor.getDataValue()
        );

        simulatedData.setDataValue(randomValue);

        // 发布到对应的主题
        String topic = "sensors/" + selectedSensor.getDataType().toLowerCase();
        mqttService.publishSensorData(topic, simulatedData);

        log.info("Simulated {} data for sensor {}: {} (Original value: {})",
                selectedSensor.getDataType(),
                selectedSensor.getSensorName(),
                randomValue,
                selectedSensor.getDataValue());
    }

    // 生成合理范围内的随机值
    private BigDecimal generateRandomValue(String dataType, BigDecimal currentValue) {
        double value = currentValue.doubleValue();
        double newValue;

        switch (dataType.toLowerCase()) {
            case "temperature":
                // 温度在合理范围内小幅波动
                newValue = Math.max(MIN_TEMPERATURE,
                        Math.min(MAX_TEMPERATURE,
                                value + (random.nextDouble() * 0.4 - 0.2))); // ±0.2度波动
                break;
            case "humidity":
                // 湿度在合理范围内小幅波动
                newValue = Math.max(MIN_HUMIDITY,
                        Math.min(MAX_HUMIDITY,
                                value + (random.nextDouble() * 2 - 1))); // ±1%波动
                break;
            default:
                newValue = value + (random.nextDouble() * 2 - 1);
        }

        return BigDecimal.valueOf(newValue).setScale(1, RoundingMode.HALF_UP);
    }
}