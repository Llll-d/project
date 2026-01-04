package com.museum.repository;

import com.museum.entity.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SensorDataRepository extends JpaRepository<SensorData, Integer> {
    // 根据设备ID查询最新的传感器数据
    List<SensorData> findByDeviceIdOrderByTimestampDesc(String deviceId);

    // 根据设备ID和传感器类型查询最新数据
    SensorData findFirstByDeviceIdAndDataTypeOrderByTimestampDesc(String deviceId, String dataType);

    // 获取每个设备最新的传感器数据
    @Query("SELECT sd FROM SensorData sd WHERE (sd.deviceId, sd.timestamp) IN " +
            "(SELECT s.deviceId, MAX(s.timestamp) FROM SensorData s GROUP BY s.deviceId)")
    List<SensorData> findLatestDataForAllDevices();

    // 获取所有不同的设备和数据类型组合的记录
    @Query("SELECT sd FROM SensorData sd WHERE (sd.deviceId, sd.dataType, sd.id) IN " +
            "(SELECT s.deviceId, s.dataType, MIN(s.id) FROM SensorData s GROUP BY s.deviceId, s.dataType)")
    List<SensorData> findAllDistinctSensors();

    // 使用更明确的方法名
    @Query("SELECT sd FROM SensorData sd WHERE sd.id = :id " +
            "AND sd.timestamp = (SELECT MAX(s.timestamp) FROM SensorData s WHERE s.id = :id)")
    SensorData getSensorById(Integer id);

    // 获取所有传感器数据，按ID排序
    @Query("SELECT sd FROM SensorData sd ORDER BY sd.id")
    List<SensorData> findAllSensors();

    // 或者按时间戳倒序排列
    @Query("SELECT sd FROM SensorData sd ORDER BY sd.timestamp DESC")
    List<SensorData> findAllSensorsOrderByTimestampDesc();

    // 优化查询方法，直接获取最新数据
    @Query("SELECT sd FROM SensorData sd WHERE sd.deviceId = :deviceId " +
            "AND sd.dataType = :dataType " +
            "AND sd.timestamp = (SELECT MAX(s.timestamp) FROM SensorData s " +
            "WHERE s.deviceId = :deviceId AND s.dataType = :dataType)")
    SensorData findLatestByDeviceIdAndType(String deviceId, String dataType);

    // 新增一个简单的查询方法，获取传感器最新数据
    @Query(value = "SELECT * FROM sensor_data WHERE id = :id ORDER BY timestamp DESC LIMIT 1",
            nativeQuery = true)
    SensorData findLatestSensorById(Integer id);

    // ============ 新增方法（核心） ============//

    /**
     * 查询所有温度数据的平均值
     * 注意：dataType的值必须是数据库中存储的实际值（如："温度"、"temperature"等）
     */
    @Query("SELECT AVG(s.dataValue) FROM SensorData s WHERE s.dataType = '温度'")
    Double findAverageTemp();

    /**
     * 查询所有湿度数据的平均值
     */
    @Query("SELECT AVG(s.dataValue) FROM SensorData s WHERE s.dataType = '湿度'")
    Double findAverageHumidity();

    /**
     * 查询最新N条传感器数据（用于实时图表）
     * 原生SQL使用数据库列名 data_value, data_type, timestamp
     */
    @Query(value = "SELECT * FROM sensor_data ORDER BY timestamp DESC LIMIT :limit",
            nativeQuery = true)
    List<SensorData> findTopNByOrderByTimestampDesc(@Param("limit") int limit);

    /**----------------------new
     * 获取最近N条传感器数据（用于实时图表）
     * 原生SQL使用数据库列名 data_value, data_type, timestamp
     */
    @Query("SELECT AVG(s.dataValue) FROM SensorData s WHERE s.dataType = '温度' AND s.timestamp > :time")
    Double findRecentAverageTemp(@Param("time") LocalDateTime time);
    // 默认获取20条
    default List<SensorData> findTop20ByOrderByTimestampDesc() {
        return findTopNByOrderByTimestampDesc(20);
    }
}