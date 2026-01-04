package com.museum.service;

import com.museum.entity.AlertRule;
import com.museum.repository.AlertRuleRepository;
import com.museum.repository.SensorDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.util.stream.Collectors;
import java.util.Optional;
import com.museum.entity.SensorData;
import java.util.ArrayList;

@Slf4j
@Service
public class AlertRuleService {
    @Autowired
    private AlertRuleRepository alertRuleRepository;

    @Autowired
    private SensorDataRepository sensorDataRepository;

    // 添加警告规则
    public AlertRule addAlertRule(AlertRule alertRule) {
        log.info("开始添加警告规则: {}", alertRule);
        AlertRule savedRule = alertRuleRepository.save(alertRule);
        log.info("警告规则添加成功: {}", savedRule);
        return savedRule;
    }

    // 获取所有警告规则
    public List<AlertRule> getAllAlertRules() {
        List<Object[]> results = alertRuleRepository.findAllWithSensorNameNative();
        List<AlertRule> alertRules = new ArrayList<>();

        for (Object[] result : results) {
            AlertRule rule = new AlertRule();
            rule.setId(((Number) result[0]).longValue());
            rule.setAlertMessage((String) result[1]);
            rule.setConditionType((String) result[2]);
            rule.setSensorId((String) result[3]);
            rule.setThreshold((BigDecimal) result[4]);
            rule.setSensorName((String) result[5]);
            rule.setDataType((String) result[6]);  // 设置数据类型
            alertRules.add(rule);
        }

        return alertRules;
    }

    // 根据传感器ID获取警告规则
    public List<AlertRule> getAlertRulesBySensorId(String sensorId) {
        return alertRuleRepository.findBySensorId(sensorId);
    }

    // 更新警告规则
    public AlertRule updateAlertRule(AlertRule alertRule) {
        return alertRuleRepository.save(alertRule);
    }

    // 删除警告规则
    public void deleteAlertRule(Long id) {
        alertRuleRepository.deleteById(id);
    }
}