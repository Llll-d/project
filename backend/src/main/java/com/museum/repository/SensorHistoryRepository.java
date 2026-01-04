package com.museum.repository;

import com.museum.entity.SensorHistoryData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface SensorHistoryRepository extends JpaRepository<SensorHistoryData, Integer> {
    // 根据传感器ID和时间范围查询历史数据
    @Query("SELECT sh FROM SensorHistoryData sh WHERE sh.sensorId = :sensorId " +
            "AND sh.timestamp BETWEEN :startTime AND :endTime " +
            "ORDER BY sh.timestamp DESC")
    List<SensorHistoryData> findBySensorIdAndTimeRange(
            @Param("sensorId") String sensorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    // 分页查询，带时间范围
    @Query("SELECT sh FROM SensorHistoryData sh " +
            "WHERE (:sensorId IS NULL OR sh.sensorId = :sensorId) " +
            "AND (:startTime IS NULL OR sh.timestamp >= :startTime) " +
            "AND (:endTime IS NULL OR sh.timestamp <= :endTime) " +
            "ORDER BY sh.timestamp DESC")
    Page<SensorHistoryData> findByTimeRange(
            @Param("sensorId") String sensorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    // ============ 核心新增方法（原生SQL，避开JPQL限制） ============

    /**
     * 查询最近N分钟的平均温度
     */
    @Query(value = "SELECT AVG(value) FROM sensor_history_data WHERE data_type = '温度' AND timestamp > :time",
            nativeQuery = true)
    Double findRecentAverageTemp(@Param("time") LocalDateTime time);

    /**
     * 查询最新的一条温度数据
     */
    @Query(value = "SELECT * FROM sensor_history_data WHERE data_type = '温度' ORDER BY timestamp DESC LIMIT 1",
            nativeQuery = true)
    SensorHistoryData findLatestTemperature();

    /**
     * 查询最近N分钟的数据（用于图表）
     */
    @Query(value = "SELECT * FROM sensor_history_data WHERE timestamp > :time ORDER BY timestamp ASC",
            nativeQuery = true)
    List<SensorHistoryData> findRecentData(@Param("time") LocalDateTime time);
}
