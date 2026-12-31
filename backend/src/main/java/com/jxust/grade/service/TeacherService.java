package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.mapper.TeacherMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 教师管理服务
 */
@Service
public class TeacherService {

    public TeacherService(TeacherMapper teacherMapper) {
        this.teacherMapper = teacherMapper;
    }

    private final TeacherMapper teacherMapper;

    public PageResult<Teacher> page(String keyword, Long departmentId, int page, int size) {
        int offset = Math.max(page - 1, 0) * size;
        long total = teacherMapper.countPage(keyword, departmentId);
        List<Teacher> records = total == 0 ? List.of()
                : teacherMapper.selectPage(keyword, departmentId, offset, size);
        return PageResult.of(total, records);
    }

    public List<Teacher> listAll() {
        return teacherMapper.listAll();
    }

    @Transactional
    public void save(Teacher teacher) {
        if (teacher.getId() == null) {
            if (teacherMapper.countByNo(teacher.getTeacherNo()) > 0) {
                throw new BusinessException("工号 " + teacher.getTeacherNo() + " 已存在");
            }
            teacherMapper.insert(teacher);
        } else {
            Teacher old = teacherMapper.findById(teacher.getId());
            if (old == null) {
                throw new BusinessException("教师不存在");
            }
            if (!old.getTeacherNo().equals(teacher.getTeacherNo())
                    && teacherMapper.countByNo(teacher.getTeacherNo()) > 0) {
                throw new BusinessException("工号 " + teacher.getTeacherNo() + " 已存在");
            }
            teacherMapper.update(teacher);
        }
    }

    @Transactional
    public void delete(Long id) {
        if (teacherMapper.countOffering(id) > 0) {
            throw new BusinessException("该教师已有开课记录，不能删除");
        }
        teacherMapper.deleteById(id);
    }
}
