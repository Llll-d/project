package com.museum.entity;

import javax.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "sensor_history_data")
public class SensorHistoryData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "sensor_id")
    private String sensorId;

    private LocalDateTime timestamp;

    @Column(name = "value")
    private BigDecimal value;

    @Transient
    private String sensorName;  // 用于显示传感器名称
}