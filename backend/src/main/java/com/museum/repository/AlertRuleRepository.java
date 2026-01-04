package com.museum.repository;

import com.museum.entity.AlertRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {
    // 根据传感器ID查询警告规则
    List<AlertRule> findBySensorId(String sensorId);

    // 修改查询，包含数据类型，并修正 GROUP BY
    @Query(value = "SELECT a.id, a.alert_message, a.condition_type, a.sensor_id, " +
            "a.threshold, sd.sensor_name, sd.data_type " +
            "FROM alert_rule a " +
            "LEFT JOIN sensor_data sd ON CAST(a.sensor_id AS UNSIGNED) = sd.id " +
            "GROUP BY a.id, a.alert_message, a.condition_type, a.sensor_id, " +
            "a.threshold, sd.sensor_name, sd.data_type",
            nativeQuery = true)
    List<Object[]> findAllWithSensorNameNative();
}