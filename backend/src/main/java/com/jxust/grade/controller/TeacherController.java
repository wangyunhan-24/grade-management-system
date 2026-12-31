package com.jxust.grade.controller;

import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.service.TeacherService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 教师管理接口
 */
@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    private final TeacherService teacherService;

    @GetMapping
    public Result<PageResult<Teacher>> page(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Long departmentId,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(teacherService.page(keyword, departmentId, page, size));
    }

    @GetMapping("/all")
    public Result<List<Teacher>> all() {
        return Result.ok(teacherService.listAll());
    }

    @PostMapping
    public Result<Void> add(@RequestBody Teacher teacher) {
        teacher.setId(null);
        teacherService.save(teacher);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Teacher teacher) {
        teacherService.save(teacher);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        teacherService.delete(id);
        return Result.ok();
    }
}
