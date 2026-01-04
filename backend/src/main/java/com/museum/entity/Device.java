package com.museum.entity;

import javax.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "device")
public class Device {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "device_name")
    private String deviceName;

    @Column(name = "is_delete")
    private Integer isDelete;

    private Integer status;

    @Column(name = "create_user")
    private String createUser;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_user")
    private String updateUser;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @Transient
    private SensorData temperatureSensor;  // 温度传感器数据

    @Transient
    private SensorData humiditySensor;     // 湿度传感器数据
}