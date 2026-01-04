package com.museum.service;

import com.museum.entity.SensorHistoryData;
import com.museum.repository.SensorHistoryRepository;
import com.museum.repository.SensorDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class SensorHistoryService {
    @Autowired
    private SensorHistoryRepository sensorHistoryRepository;

    @Autowired
    private SensorDataRepository sensorDataRepository;

    // 根据传感器ID和时间范围查询历史数据
    public List<SensorHistoryData> getHistoryData(String sensorId,
                                                  LocalDateTime startTime, LocalDateTime endTime) {
        List<SensorHistoryData> historyData = sensorHistoryRepository
                .findBySensorIdAndTimeRange(sensorId, startTime, endTime);

        // 获取传感器名称
        if (!historyData.isEmpty()) {
            String sensorName = sensorDataRepository.findById(Integer.valueOf(sensorId))
                    .map(sensor -> sensor.getSensorName())
                    .orElse("未知传感器");
            historyData.forEach(data -> data.setSensorName(sensorName));
        }

        return historyData;
    }

    // 分页查询历史数据
    public Map<String, Object> getHistoryDataWithPagination(
            String sensorId, LocalDateTime startTime,
            LocalDateTime endTime, Pageable pageable) {
        Page<SensorHistoryData> page = sensorHistoryRepository
                .findByTimeRange(sensorId, startTime, endTime, pageable);
        // 设置传感器名称
        if (sensorId != null) {
            String sensorName = sensorDataRepository.findById(Integer.valueOf(sensorId))
                    .map(sensor -> sensor.getSensorName())
                    .orElse("未知传感器");
            page.getContent().forEach(data -> data.setSensorName(sensorName));
        }
        Map<String, Object> response = new HashMap<>();
        response.put("records", page.getContent());
        response.put("total", page.getTotalElements());
        response.put("totalPages", page.getTotalPages());
        response.put("currentPage", page.getNumber());

        return response;
    }
    // 添加保存历史数据的方法
    public SensorHistoryData saveHistoryData(SensorHistoryData historyData) {
        return sensorHistoryRepository.save(historyData);
    }
}