package com.jxust.grade.controller;

import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Course;
import com.jxust.grade.service.CourseService;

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
 * 课程管理接口
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    private final CourseService courseService;

    @GetMapping
    public Result<PageResult<Course>> page(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String courseType,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return Result.ok(courseService.page(keyword, courseType, page, size));
    }

    @GetMapping("/all")
    public Result<List<Course>> all() {
        return Result.ok(courseService.listAll());
    }

    @PostMapping
    public Result<Void> add(@RequestBody Course course) {
        course.setId(null);
        courseService.save(course);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Course course) {
        courseService.save(course);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.ok();
    }
}
