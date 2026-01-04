package com.museum.service;

import com.museum.entity.SensorData;
import com.museum.repository.SensorDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class SensorDataService {
    @Autowired
    private SensorDataRepository sensorDataRepository;

    // 添加传感器数据
    public SensorData addSensorData(SensorData sensorData) {
        sensorData.setTimestamp(LocalDateTime.now());
        return sensorDataRepository.save(sensorData);
    }

    // 获取设备的最新传感器数据
    public List<SensorData> getLatestDataByDeviceId(String deviceId) {
        return sensorDataRepository.findByDeviceIdOrderByTimestampDesc(deviceId);
    }

    // 获取设备的详细数据
    public SensorData getLatestDetail(String deviceId) {
        try {
            Optional<SensorData> sensorData = sensorDataRepository.findById(Integer.valueOf(deviceId));
            return sensorData.orElse(null);  // 如果找不到数据返回 null，而不是抛出异常
        } catch (NumberFormatException e) {
            return null;  // 如果 deviceId 不是有效的数字，返回 null
        }
    }

    // 获取设备特定类型的最新传感器数据
    public SensorData getLatestDataByDeviceIdAndType(String deviceId, String dataType) {
        return sensorDataRepository.findFirstByDeviceIdAndDataTypeOrderByTimestampDesc(deviceId, dataType);
    }

    // 更新传感器数据
    public SensorData updateSensorData(SensorData sensorData) {
        return sensorDataRepository.save(sensorData);
    }

    // 删除传感器数据
    public void deleteSensorData(Integer id) {
        sensorDataRepository.deleteById(id);
    }

    // 获取所有传感器的最新数据
    public List<SensorData> getAllLatestSensorData() {
        return sensorDataRepository.findLatestDataForAllDevices();
    }

    // 获取每个设备的最新数据
    public List<SensorData> getLatestSensorData() {
        return sensorDataRepository.findLatestDataForAllDevices();
    }

    // 获取所有传感器
    public List<SensorData> getAllSensors() {
        return sensorDataRepository.findAllDistinctSensors();
    }

    // 根据ID获取传感器数据
    public SensorData getSensorById(Integer id) {
        return sensorDataRepository.getSensorById(id);
    }

    // 使用 JpaRepository 提供的 findById 方法
    public Optional<SensorData> findSensorById(Integer id) {
        return sensorDataRepository.findById(id);
    }

    // 获取所有传感器数据
    public List<SensorData> findAllSensors() {
        return sensorDataRepository.findAllSensors();
    }

    // 获取所有传感器数据，按时间戳倒序排列
    public List<SensorData> findAllSensorsOrderByTimestamp() {
        return sensorDataRepository.findAllSensorsOrderByTimestampDesc();
    }

    // 如果需要分页，可以添加分页方法
    public Page<SensorData> findAllSensorsWithPagination(Pageable pageable) {
        return sensorDataRepository.findAll(pageable);
    }
}