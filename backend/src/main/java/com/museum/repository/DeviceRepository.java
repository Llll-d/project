package com.museum.repository;

import com.museum.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, Integer> {
    List<Device> findByIsDelete(Integer isDelete);

    List<Device> findByIsDeleteAndStatus(Integer isDelete, Integer status);

    @Query(value = "SELECT * FROM device", nativeQuery = true)
    List<Device> findAllDevices();

    @Query("SELECT d FROM Device d WHERE d.deviceName LIKE %:name%")
    List<Device> findByDeviceNameLike(String name);
}