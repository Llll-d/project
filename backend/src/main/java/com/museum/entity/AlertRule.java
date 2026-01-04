package com.museum.entity;

import javax.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "AlertRule")
public class AlertRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sensor_id")
    private String sensorId;

    @Transient
    private String sensorName;

    @Transient
    private String dataType;

    @Column(name = "condition_type")
    private String conditionType;

    private BigDecimal threshold;

    @Column(name = "alert_message")
    private String alertMessage;

    public AlertRule() {}

    public AlertRule(Long id, String sensorId, String sensorName,
                     String conditionType, BigDecimal threshold, String alertMessage) {
        this.id = id;
        this.sensorId = sensorId;
        this.sensorName = sensorName;
        this.conditionType = conditionType;
        this.threshold = threshold;
        this.alertMessage = alertMessage;
    }
}