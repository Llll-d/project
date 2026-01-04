package com.museum.entity;

import javax.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "AlertRecord")
public class AlertRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "alert_rule_id")
    private Long alertRuleId;

    @Column(name = "sensor_id")
    private String sensorId;

    @Column(name = "triggered_at")
    private LocalDateTime triggeredAt;

    @Column(name = "alert_message")
    private String alertMessage;

    @Transient
    private String sensorName;  // 用于显示传感器名称
}