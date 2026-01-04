package com.museum.repository;

import com.museum.entity.AlertRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface AlertRecordRepository extends JpaRepository<AlertRecord, Long> {
    // 根据传感器ID查询警告记录
    List<AlertRecord> findBySensorIdOrderByTriggeredAtDesc(String sensorId);

    // 根据警告规则ID查询警告记录
    List<AlertRecord> findByAlertRuleIdOrderByTriggeredAtDesc(Long alertRuleId);

    // 分页查询所有告警记录，并关联传感器名称
    @Query(value = "SELECT ar.id, ar.alert_message, ar.alert_rule_id, ar.sensor_id, " +
            "ar.triggered_at, sd.sensor_name " +
            "FROM alert_record ar " +
            "LEFT JOIN sensor_data sd ON ar.sensor_id = sd.id " +
            "ORDER BY ar.triggered_at DESC",
            countQuery = "SELECT count(*) FROM alert_record",
            nativeQuery = true)
    Page<Object[]> findAllWithSensorName(Pageable pageable);
}