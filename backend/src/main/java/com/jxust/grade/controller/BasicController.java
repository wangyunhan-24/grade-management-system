package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Clazz;
import com.jxust.grade.entity.Department;
import com.jxust.grade.entity.Major;
import com.jxust.grade.service.BasicDataService;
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
 * 院系、专业、班级等基础数据接口
 */
@RestController
@RequestMapping("/api/basic")
public class BasicController {

    public BasicController(BasicDataService basicDataService) {
        this.basicDataService = basicDataService;
    }

    private final BasicDataService basicDataService;

    @GetMapping("/departments")
    public Result<List<Department>> departments() {
        return Result.ok(basicDataService.listDepartments());
    }

    @PostMapping("/departments")
    public Result<Void> addDepartment(@RequestBody Department department) {
        department.setId(null);
        basicDataService.saveDepartment(department);
        return Result.ok();
    }

    @PutMapping("/departments")
    public Result<Void> updateDepartment(@RequestBody Department department) {
        basicDataService.saveDepartment(department);
        return Result.ok();
    }

    @DeleteMapping("/departments/{id}")
    public Result<Void> deleteDepartment(@PathVariable Long id) {
        basicDataService.deleteDepartment(id);
        return Result.ok();
    }

    @GetMapping("/majors")
    public Result<List<Major>> majors() {
        return Result.ok(basicDataService.listMajors());
    }

    @PostMapping("/majors")
    public Result<Void> addMajor(@RequestBody Major major) {
        major.setId(null);
        basicDataService.saveMajor(major);
        return Result.ok();
    }

    @PutMapping("/majors")
    public Result<Void> updateMajor(@RequestBody Major major) {
        basicDataService.saveMajor(major);
        return Result.ok();
    }

    @DeleteMapping("/majors/{id}")
    public Result<Void> deleteMajor(@PathVariable Long id) {
        basicDataService.deleteMajor(id);
        return Result.ok();
    }

    @GetMapping("/classes")
    public Result<List<Clazz>> classes(@RequestParam(required = false) Long majorId,
                                       @RequestParam(required = false) String keyword) {
        return Result.ok(basicDataService.listClasses(majorId, keyword));
    }

    @PostMapping("/classes")
    public Result<Void> addClazz(@RequestBody Clazz clazz) {
        clazz.setId(null);
        basicDataService.saveClazz(clazz);
        return Result.ok();
    }

    @PutMapping("/classes")
    public Result<Void> updateClazz(@RequestBody Clazz clazz) {
        basicDataService.saveClazz(clazz);
        return Result.ok();
    }

    @DeleteMapping("/classes/{id}")
    public Result<Void> deleteClazz(@PathVariable Long id) {
        basicDataService.deleteClazz(id);
        return Result.ok();
    }
}
