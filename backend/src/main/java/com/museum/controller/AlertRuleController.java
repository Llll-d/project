package com.museum.controller;

import com.museum.common.Result;
import com.museum.entity.AlertRule;
import com.museum.service.AlertRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/alert-rule")
public class AlertRuleController {
    @Autowired
    private AlertRuleService alertRuleService;

    @PostMapping("/add")
    public Result<?> addAlertRule(@RequestBody AlertRule alertRule) {
        log.info("接收到添加警告规则请求: {}", alertRule);
        AlertRule result = alertRuleService.addAlertRule(alertRule);
        log.info("警告规则添加完成: {}", result);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<?> getAllAlertRules() {
        return Result.success(alertRuleService.getAllAlertRules());
    }

    @GetMapping("/list/{sensorId}")
    public Result<?> getAlertRulesBySensorId(@PathVariable String sensorId) {
        return Result.success(alertRuleService.getAlertRulesBySensorId(sensorId));
    }

    @PutMapping("/update")
    public Result<?> updateAlertRule(@RequestBody AlertRule alertRule) {
        return Result.success(alertRuleService.updateAlertRule(alertRule));
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> deleteAlertRule(@PathVariable Long id) {
        alertRuleService.deleteAlertRule(id);
        return Result.success(null);
    }
}