package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.service.StatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 成绩统计分析接口
 */
@RestController
@RequestMapping("/api/stat")
public class StatController {

    public StatController(StatService statService) {
        this.statService = statService;
    }

    private final StatService statService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(statService.overview());
    }

    @GetMapping("/offering/{offeringId}")
    public Result<Map<String, Object>> offeringStat(@PathVariable Long offeringId) {
        return Result.ok(statService.offeringStat(offeringId));
    }

    @GetMapping("/class-rank")
    public Result<List<Map<String, Object>>> classRank(@RequestParam(required = false) String semester) {
        return Result.ok(statService.classRank(semester));
    }

    @GetMapping("/major-rank")
    public Result<List<Map<String, Object>>> majorRank(@RequestParam(required = false) String semester) {
        return Result.ok(statService.majorRank(semester));
    }
}
