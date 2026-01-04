package com.museum.service;

//import com.museum.repository.SensorDataRepository;
import com.museum.repository.SensorHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
@Service
public class TempRecommendationService {

    private static final Logger log = LoggerFactory.getLogger(TempRecommendationService.class);

    @Autowired
    private WeatherService weatherService;

    @Autowired
    private SensorHistoryRepository  sensorHistoryRepository;

    /**
     * 项目启动时测试服务可用性
     */
    @PostConstruct
    public void init() {
        log.info("温度推荐服务初始化完成");
        log.info("福州当前室外温度：{}°C", getRecommendation().get("outdoorTemp"));
    }

    /**
     * 获取温度推荐方案
     */
    public Map<String, Object> getRecommendation() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 获取室外温度（福州城市ID）
            Map<String, Object> weather = weatherService.getCurrentWeather("福州");
            String tempStr = weather.get("temp").toString();
            double outdoorTemp = Double.parseDouble(tempStr);

            // 2. 获取室内平均温度（处理null情况）
            // 查询最近1分钟的平均温度（更实时）new
            LocalDateTime oneMinuteAgo = LocalDateTime.now().minusMinutes(1);
            Double indoorTemp = sensorHistoryRepository.findRecentAverageTemp(oneMinuteAgo);
            if (indoorTemp == null) {
                log.warn("未获取到室内传感器数据，使用默认值22°C");
                indoorTemp = 22.0;
            }

            // 3. 计算推荐温度
            double recommendedTemp = calculateOptimalTemp(outdoorTemp, indoorTemp);

            // 4. 组装结果（保留1位小数）
            result.put("outdoorTemp", Math.round(outdoorTemp * 10) / 10.0);
            result.put("indoorTemp", Math.round(indoorTemp * 10) / 10.0);
            result.put("recommendedTemp", recommendedTemp);
            result.put("savingRate", calculateSavingRate(indoorTemp, recommendedTemp));
            result.put("weatherText", weather.get("text")); // 天气描述
            result.put("status", "success");

            log.info("推荐成功：室外{}°C，室内{}°C，推荐{}°C",
                    outdoorTemp, indoorTemp, recommendedTemp);

        } catch (Exception e) {
            log.error("温度推荐系统错误: {}", e.getMessage());
            // 出错时返回安全默认值
            result.put("status", "error");
            result.put("message", e.getMessage());
            result.put("outdoorTemp", 25);
            result.put("indoorTemp", 22);
            result.put("recommendedTemp", 24);
            result.put("savingRate", 0);
            result.put("weatherText", "未知");
        }

        return result;
    }

    /**
     * 核心算法：根据室内外温度计算最优空调温度
     * 规则：
     * - 夏季(>30°C)：26°C（国家标准）
     * - 冬季(<10°C)：20°C（舒适节能）
     * - 春秋季：基于室内外温度动态调整，但限制在舒适区间[20,26]
     */
    private double calculateOptimalTemp(double outdoorTemp, double indoorTemp) {
        // 夏季高温
        if (outdoorTemp > 30) {
            return 26.0;
        }
        // 冬季低温
        else if (outdoorTemp < 10) {
            return 20.0;
        }
        // 春秋季节：动态计算，但限制在舒适区间
        else {
            // 计算平均值
            double avgTemp = (outdoorTemp + indoorTemp) / 2;
            // 限制在20-26°C之间
            return Math.max(20, Math.min(26, avgTemp));
        }
    }

    /**
     * 计算预计节能率（带上限限制）
     * 规则：温度每调节1°C，能耗变化约10%
     * 上限：最多显示50%
     */
    private double calculateSavingRate(Double currentTemp, double recommendedTemp) {
        double tempDiff = Math.abs(currentTemp - recommendedTemp);
        double savingRate = tempDiff * 10; // 每度10%
        // 限制最大显示值为50%
        return Math.min(50, Math.round(savingRate * 10) / 10.0);
    }
}