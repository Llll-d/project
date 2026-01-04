package com.museum.controller;

import com.museum.common.Result;
import com.museum.entity.AlertRecord;
import com.museum.service.AlertRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/alert-record")
public class AlertRecordController {
    @Autowired
    private AlertRecordService alertRecordService;

    @PostMapping("/add")
    public Result<?> addAlertRecord(@RequestBody AlertRecord alertRecord) {
        return Result.success(alertRecordService.addAlertRecord(alertRecord));
    }

    @GetMapping("/list")
    public Result<?> getAlertRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageRequest = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "triggered_at"));
        return Result.success(alertRecordService.findAllWithPagination(pageRequest));
    }

    @GetMapping("/list/sensor/{sensorId}")
    public Result<?> getAlertRecordsBySensorId(@PathVariable String sensorId) {
        return Result.success(alertRecordService.getAlertRecordsBySensorId(sensorId));
    }

    @GetMapping("/list/rule/{ruleId}")
    public Result<?> getAlertRecordsByRuleId(@PathVariable Long ruleId) {
        return Result.success(alertRecordService.getAlertRecordsByRuleId(ruleId));
    }

    @PutMapping("/update")
    public Result<?> updateAlertRecord(@RequestBody AlertRecord alertRecord) {
        return Result.success(alertRecordService.updateAlertRecord(alertRecord));
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> deleteAlertRecord(@PathVariable Long id) {
        alertRecordService.deleteAlertRecord(id);
        return Result.success(null);
    }
}