package com.museum.controller;

import com.museum.common.Result;
import com.museum.service.TempRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendation")
public class RecommendationController {
    @Autowired
    private TempRecommendationService recommendationService;

    @GetMapping
    public Result getTempRecommendation() {
        return Result.success(recommendationService.getRecommendation());
    }
}