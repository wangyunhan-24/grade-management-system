package com.jxust.grade.controller;

import com.jxust.grade.common.LoginUser;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.service.OfferingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 开课管理接口
 */
@RestController
@RequestMapping("/api/offerings")
public class OfferingController {

    public OfferingController(OfferingService offeringService) {
        this.offeringService = offeringService;
    }

    private final OfferingService offeringService;

    @GetMapping
    public Result<PageResult<CourseOffering>> page(@RequestParam(required = false) Long teacherId,
                                                   @RequestParam(required = false) Long clazzId,
                                                   @RequestParam(required = false) String semester,
                                                   @RequestParam(required = false) String keyword,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "10") int size,
                                                   HttpServletRequest request) {
        LoginUser user = currentUser(request);
        Long realTeacherId = "TEACHER".equals(user.getRole()) ? user.getRefId() : teacherId;
        return Result.ok(offeringService.page(realTeacherId, clazzId, semester, keyword, page, size));
    }

    @GetMapping("/semesters")
    public Result<List<String>> semesters() {
        return Result.ok(offeringService.listSemesters());
    }

    @GetMapping("/{id}")
    public Result<CourseOffering> detail(@PathVariable Long id) {
        return Result.ok(offeringService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody CourseOffering offering) {
        offering.setId(null);
        offeringService.create(offering);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        offeringService.delete(id);
        return Result.ok();
    }

    /**
     * 管理员退回成绩，把已提交的记录改回待录入，任课教师可以重新录入
     */
    @PostMapping("/{id}/reopen")
    public Result<Void> reopen(@PathVariable Long id, HttpServletRequest request) {
        LoginUser user = currentUser(request);
        if (!"ADMIN".equals(user.getRole())) {
            throw new com.jxust.grade.common.BusinessException("只有管理员可以退回成绩");
        }
        offeringService.reopen(id);
        return Result.ok();
    }

    private LoginUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        LoginUser user = null;
        if (session != null) {
            user = (LoginUser) session.getAttribute("loginUser");
        }
        if (user == null) {
            throw new com.jxust.grade.common.BusinessException(401, "请先登录");
        }
        return user;
    }
}
