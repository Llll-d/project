package com.museum.entity;

import javax.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "SensorData")
public class SensorData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "device_id")
    private String deviceId;

    @Column(name = "sensor_name")
    private String sensorName;

    @Column(name = "data_value")
    private BigDecimal dataValue;

    @Column(name = "data_type")
    private String dataType;

    private LocalDateTime timestamp;
}