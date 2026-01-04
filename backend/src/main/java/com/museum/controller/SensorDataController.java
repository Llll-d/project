package com.museum.controller;

import com.museum.common.Result;
import com.museum.entity.SensorData;
import com.museum.service.SensorDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sensor")
public class SensorDataController {
    @Autowired
    private SensorDataService sensorDataService;

    @PostMapping("/add")
    public Result<?> addSensorData(@RequestBody SensorData sensorData) {
        return Result.success(sensorDataService.addSensorData(sensorData));
    }

    @GetMapping("/latest/{deviceId}")
    public Result<?> getLatestData(@PathVariable String deviceId) {
        return Result.success(sensorDataService.getLatestDataByDeviceId(deviceId));
    }

    @GetMapping("/detail/{deviceId}")
    public Result<?> getDetailData(@PathVariable String deviceId) {
        SensorData sensorData = sensorDataService.getLatestDetail(deviceId);
        if (sensorData == null) {
            return Result.error("未找到传感器数据");
        }
        return Result.success(sensorData);
    }

    @GetMapping("/latest/{deviceId}/{dataType}")
    public Result<?> getLatestDataByType(
            @PathVariable String deviceId,
            @PathVariable String dataType) {
        return Result.success(sensorDataService.getLatestDataByDeviceIdAndType(deviceId, dataType));
    }

    @PutMapping("/update")
    public Result<?> updateSensorData(@RequestBody SensorData sensorData) {
        return Result.success(sensorDataService.updateSensorData(sensorData));
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> deleteSensorData(@PathVariable Integer id) {
        sensorDataService.deleteSensorData(id);
        return Result.success(null);
    }

    @GetMapping("/list")
    public Result<?> getAllSensorData() {
        return Result.success(sensorDataService.findAllSensors());
    }


}