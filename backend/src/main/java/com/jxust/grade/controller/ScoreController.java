package com.jxust.grade.controller;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.LoginUser;
import com.jxust.grade.common.Result;
import com.jxust.grade.dto.ScoreBatchDTO;
import com.jxust.grade.entity.Score;
import com.jxust.grade.service.ScoreService;
import com.jxust.grade.service.StatService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 成绩录入与查询接口
 * 当前登录人从 session 里取，取法和课本里 request.getSession().getAttribute 一样
 */
@RestController
@RequestMapping("/api/scores")
public class ScoreController {

    private final ScoreService scoreService;
    private final StatService statService;

    public ScoreController(ScoreService scoreService, StatService statService) {
        this.scoreService = scoreService;
        this.statService = statService;
    }

    @GetMapping("/offering/{offeringId}")
    public Result<List<Score>> listByOffering(@PathVariable Long offeringId, HttpServletRequest request) {
        return Result.ok(scoreService.listByOffering(offeringId, currentUser(request)));
    }

    @PostMapping("/batch")
    public Result<Integer> saveBatch(@RequestBody ScoreBatchDTO dto, HttpServletRequest request) {
        return Result.ok(scoreService.saveBatch(dto, currentUser(request)));
    }

    @PostMapping("/offering/{offeringId}/submit")
    public Result<Void> submit(@PathVariable Long offeringId, HttpServletRequest request) {
        scoreService.submit(offeringId, currentUser(request));
        return Result.ok();
    }

    @GetMapping("/my")
    public Result<List<Score>> myScores(@RequestParam(required = false) String semester,
                                        HttpServletRequest request) {
        LoginUser user = currentUser(request);
        if (user.getRefId() == null) {
            throw new BusinessException("当前账号没有绑定学生信息");
        }
        return Result.ok(scoreService.listByStudent(user.getRefId(), semester));
    }

    @GetMapping("/my/stat")
    public Result<Map<String, Object>> myStat(HttpServletRequest request) {
        LoginUser user = currentUser(request);
        if (user.getRefId() == null) {
            throw new BusinessException("当前账号没有绑定学生信息");
        }
        return Result.ok(statService.studentStat(user.getRefId()));
    }

    private LoginUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        LoginUser user = null;
        if (session != null) {
            user = (LoginUser) session.getAttribute("loginUser");
        }
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }
        return user;
    }
}
