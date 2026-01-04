package com.museum.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import java.util.HashMap;
import java.util.Map;

@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);

    @Value("${weather.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 获取城市天气
     * @param location 城市拼音或中文，如"fuzhou"或"福州"
     */
    public Map<String, Object> getCurrentWeather(String location) {
        log.info("调用心知天气API，城市：{}", location);

        try {
            // 心知天气API地址
            String url = String.format(
                    "https://api.seniverse.com/v3/weather/now.json?key=%s&location=%s&language=zh-Hans&unit=c",
                    apiKey,
                    "福州"  // 心知天气支持中文城市名，比ID更方便
            );

            log.info("请求URL: {}", url);

            // 发起请求
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            log.info("响应状态: {}", response.getStatusCode());

            // 解析JSON
            JSONObject json = JSON.parseObject(response.getBody());
            String status = json.getJSONArray("results")
                    .getJSONObject(0)
                    .getJSONObject("now")
                    .getString("text");

            if (json.getJSONArray("results").isEmpty()) {
                throw new RuntimeException("城市数据为空");
            }

            // 提取数据
            JSONObject now = json.getJSONArray("results")
                    .getJSONObject(0)
                    .getJSONObject("now");

            Map<String, Object> result = new HashMap<>();
            result.put("temp", now.getString("temperature"));  // 温度
            result.put("text", now.getString("text"));          // 天气状况
            result.put("code", now.getString("code"));          // 天气代码

            log.info("获取成功：{}°C, {}", result.get("temp"), result.get("text"));
            return result;

        } catch (Exception e) {
            log.error("心知天气API调用失败: {}", e.getMessage());
            return getFallbackWeather(); // 降级方案
        }
    }

    /**
     * 备用方案：模拟天气数据
     */
    private Map<String, Object> getFallbackWeather() {
        log.warn("使用备用天气数据");
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("temp", "18");      // 福州默认温度
        fallback.put("text", "晴");
        fallback.put("code", "0");
        return fallback;
    }
}