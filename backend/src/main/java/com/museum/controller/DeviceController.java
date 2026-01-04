package com.museum.controller;

import com.museum.common.Result;
import com.museum.entity.Device;
import com.museum.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/device")
public class DeviceController {
    @Autowired
    private DeviceService deviceService;

    @PostMapping("/add")
    public Result<?> addDevice(@RequestBody Device device) {
        return Result.success(deviceService.addDevice(device));
    }

    @GetMapping("/list")
    public Result<?> getAllDevices(@RequestParam(required = false) Integer status) {
        return Result.success(deviceService.getAllDevices(status));
    }

    @PutMapping("/update")
    public Result<?> updateDevice(@RequestBody Device device) {
        return Result.success(deviceService.updateDevice(device));
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> deleteDevice(@PathVariable Integer id) {
        return deviceService.deleteDevice(id) ?
                Result.success(null) : Result.error("删除失败");
    }

    @GetMapping("/test/list")
    public Result<?> getAllDevicesForTest() {
        return Result.success(deviceService.getAllDevicesForTest());
    }

    @GetMapping("/search")
    public Result<?> searchDevices(@RequestParam String name) {
        return Result.success(deviceService.searchDevices(name));
    }
}