package com.museum.controller;

import com.museum.common.Result;
import com.museum.service.SensorHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/sensor-history")
public class SensorHistoryController {
    @Autowired
    private SensorHistoryService sensorHistoryService;
    @GetMapping("/list")
    public Result<?> getHistoryData(
            @RequestParam(required = false) String sensorId,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageRequest pageRequest = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "timestamp"));

        return Result.success(sensorHistoryService.getHistoryDataWithPagination(
                sensorId, startTime, endTime, pageRequest));
    }
    @GetMapping("/list/{sensorId}")
    public Result<?> getHistoryDataBySensor(
            @PathVariable String sensorId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {

        return Result.success(sensorHistoryService.getHistoryData(sensorId, startTime, endTime));
    }
}