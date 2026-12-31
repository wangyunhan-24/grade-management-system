package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.Clazz;
import com.jxust.grade.entity.Department;
import com.jxust.grade.entity.Major;
import com.jxust.grade.mapper.ClazzMapper;
import com.jxust.grade.mapper.DepartmentMapper;
import com.jxust.grade.mapper.MajorMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 院系、专业、班级等基础数据服务
 */
@Service
public class BasicDataService {

    public BasicDataService(DepartmentMapper departmentMapper, MajorMapper majorMapper, ClazzMapper clazzMapper) {
        this.departmentMapper = departmentMapper;
        this.majorMapper = majorMapper;
        this.clazzMapper = clazzMapper;
    }

    private final DepartmentMapper departmentMapper;
    private final MajorMapper majorMapper;
    private final ClazzMapper clazzMapper;

    public List<Department> listDepartments() {
        return departmentMapper.listAll();
    }

    public void saveDepartment(Department department) {
        if (department.getName() == null || department.getName().isBlank()) {
            throw new BusinessException("院系名称不能为空");
        }
        if (department.getId() == null) {
            departmentMapper.insert(department);
        } else {
            departmentMapper.update(department);
        }
    }

    public void deleteDepartment(Long id) {
        if (majorMapper.countByDepartment(id) > 0) {
            throw new BusinessException("该院系下还有专业，不能删除");
        }
        departmentMapper.deleteById(id);
    }

    public List<Major> listMajors() {
        return majorMapper.listAll();
    }

    public void saveMajor(Major major) {
        if (major.getName() == null || major.getName().isBlank()) {
            throw new BusinessException("专业名称不能为空");
        }
        if (major.getDepartmentId() == null) {
            throw new BusinessException("请选择所属院系");
        }
        if (major.getId() == null) {
            majorMapper.insert(major);
        } else {
            majorMapper.update(major);
        }
    }

    public void deleteMajor(Long id) {
        if (majorMapper.countClazzByMajor(id) > 0) {
            throw new BusinessException("该专业下还有班级，不能删除");
        }
        majorMapper.deleteById(id);
    }

    public List<Clazz> listClasses(Long majorId, String keyword) {
        return clazzMapper.list(majorId, keyword);
    }

    public void saveClazz(Clazz clazz) {
        if (clazz.getName() == null || clazz.getName().isBlank()) {
            throw new BusinessException("班级名称不能为空");
        }
        if (clazz.getMajorId() == null) {
            throw new BusinessException("请选择所属专业");
        }
        if (clazz.getId() == null) {
            clazzMapper.insert(clazz);
        } else {
            clazzMapper.update(clazz);
        }
    }

    public void deleteClazz(Long id) {
        if (clazzMapper.countStudent(id) > 0) {
            throw new BusinessException("该班级下还有学生，不能删除");
        }
        clazzMapper.deleteById(id);
    }
}
