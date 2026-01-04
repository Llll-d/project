package com.museum.service;

import com.museum.entity.AlertRecord;
import com.museum.repository.AlertRecordRepository;
import com.museum.repository.SensorDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.util.HashMap;
import com.museum.entity.SensorData;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AlertRecordService {
    @Autowired
    private AlertRecordRepository alertRecordRepository;

    @Autowired
    private SensorDataRepository sensorDataRepository;

    // 添加警告记录
    public AlertRecord addAlertRecord(AlertRecord alertRecord) {
        alertRecord.setTriggeredAt(LocalDateTime.now());
        return alertRecordRepository.save(alertRecord);
    }

    // 根据传感器ID获取警告记录
    public List<AlertRecord> getAlertRecordsBySensorId(String sensorId) {
        return alertRecordRepository.findBySensorIdOrderByTriggeredAtDesc(sensorId);
    }

    // 根据警告规则ID获取警告记录
    public List<AlertRecord> getAlertRecordsByRuleId(Long alertRuleId) {
        return alertRecordRepository.findByAlertRuleIdOrderByTriggeredAtDesc(alertRuleId);
    }

    // 更新警告记录
    public AlertRecord updateAlertRecord(AlertRecord alertRecord) {
        return alertRecordRepository.save(alertRecord);
    }

    // 删除警告记录
    public void deleteAlertRecord(Long id) {
        alertRecordRepository.deleteById(id);
    }

    // 分页查询历史数据
    public Map<String, Object> findAllWithPagination(Pageable pageable) {
        Page<Object[]> page = alertRecordRepository.findAllWithSensorName(pageable);
        List<AlertRecord> records = new ArrayList<>();

        log.info("查询到的总记录数: {}", page.getTotalElements());
        log.info("当前页面内容: {}", page.getContent());

        for (Object[] result : page.getContent()) {
            log.info("处理记录: {}", java.util.Arrays.toString(result));

            AlertRecord record = new AlertRecord();
            record.setId(((Number) result[0]).longValue());
            record.setAlertMessage((String) result[1]);
            record.setAlertRuleId(((Number) result[2]).longValue());
            record.setSensorId((String) result[3]);

            // 转换 Timestamp 为 LocalDateTime
            Timestamp timestamp = (Timestamp) result[4];
            record.setTriggeredAt(timestamp.toLocalDateTime());

            try {
                log.info("开始查询传感器，ID: {}", record.getSensorId());
                Integer sensorId = Integer.valueOf(record.getSensorId());
                SensorData sensor = sensorDataRepository.findLatestSensorById(sensorId);
                log.info("查询结果: {}", sensor);

                record.setSensorName(sensor != null ? sensor.getSensorName() : "未知传感器");
            } catch (Exception e) {
                log.error("处理传感器数据时出错: ", e);
                record.setSensorName("未知传感器");
            }

            records.add(record);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("records", records);
        response.put("total", page.getTotalElements());
        response.put("totalPages", page.getTotalPages());
        response.put("currentPage", page.getNumber());

        return response;
    }
}