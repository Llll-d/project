package com.museum.service;

import com.museum.entity.Device;
import com.museum.repository.DeviceRepository;
import com.museum.entity.SensorData;
import com.museum.service.SensorDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class DeviceService {
    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private SensorDataService sensorDataService;

    public Device addDevice(Device device) {
        device.setCreateTime(LocalDateTime.now());
        device.setIsDelete(1);
        device.setStatus(0);
        return deviceRepository.save(device);
    }

    public List<Device> getAllDevices(Integer status) {
        // 第一步：查询设备列表
        List<Device> devices;
        if (status != null) {
            devices = deviceRepository.findByIsDeleteAndStatus(1, status);
        } else {
            devices = deviceRepository.findByIsDelete(1);
        }

        // 第二步：查询每个设备的传感器数据
        for (Device device : devices) {
            // 查询温度传感器
            SensorData temperatureSensor = sensorDataService.getLatestDataByDeviceIdAndType(
                    String.valueOf(device.getId()), "temperature");
            device.setTemperatureSensor(temperatureSensor);

            // 查询湿度传感器
            SensorData humiditySensor = sensorDataService.getLatestDataByDeviceIdAndType(
                    String.valueOf(device.getId()), "humidity");
            device.setHumiditySensor(humiditySensor);
        }

        return devices;
    }

    public Device updateDevice(Device device) {
        // 先查询原有数据
        Device existingDevice = deviceRepository.findById(device.getId())
                .orElseThrow(() -> new RuntimeException("设备不存在"));

        // 只更新允许修改的字段
        existingDevice.setDeviceName(device.getDeviceName());  // 更新设备名称
        existingDevice.setStatus(device.getStatus());          // 更新状态
        existingDevice.setUpdateTime(LocalDateTime.now());     // 设置更新时间
        existingDevice.setUpdateUser(device.getUpdateUser());  // 设置更新人

        // 其他字段保持不变
        return deviceRepository.save(existingDevice);
    }

    public boolean deleteDevice(Integer id) {
        Device device = deviceRepository.findById(id).orElse(null);
        if (device != null) {
            device.setIsDelete(0);
            device.setUpdateTime(LocalDateTime.now());
            deviceRepository.save(device);
            return true;
        }
        return false;
    }

    public List<Device> getAllDevicesForTest() {
        List<Device> allDevices = deviceRepository.findAllDevices();
        log.info("所有设备数据: {}", allDevices);
        return allDevices;
    }

    public List<Device> searchDevices(String name) {
        List<Device> devices = deviceRepository.findByDeviceNameLike(name);
        log.info("按名称 {} 查询结果: {}", name, devices);
        return devices;
    }
}