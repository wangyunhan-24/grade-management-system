package com.jxust.grade.controller;

import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Student;
import com.jxust.grade.service.StudentService;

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
 * 学生管理接口
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    private final StudentService studentService;

    @GetMapping
    public Result<PageResult<Student>> page(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Long clazzId,
                                            @RequestParam(required = false) Long majorId,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(studentService.page(keyword, clazzId, majorId, page, size));
    }

    @GetMapping("/clazz/{clazzId}")
    public Result<List<Student>> listByClazz(@PathVariable Long clazzId) {
        return Result.ok(studentService.listByClazz(clazzId));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Student student) {
        student.setId(null);
        studentService.save(student);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Student student) {
        studentService.save(student);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return Result.ok();
    }
}
