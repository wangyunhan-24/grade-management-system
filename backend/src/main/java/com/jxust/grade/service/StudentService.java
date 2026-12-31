package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.Student;
import com.jxust.grade.mapper.StudentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;

/**
 * 学生管理服务
 */
@Service
public class StudentService {

    public StudentService(StudentMapper studentMapper) {
        this.studentMapper = studentMapper;
    }

    private final StudentMapper studentMapper;

    public PageResult<Student> page(String keyword, Long clazzId, Long majorId, int page, int size) {
        int offset = Math.max(page - 1, 0) * size;
        long total = studentMapper.countPage(keyword, clazzId, majorId);
        List<Student> records = total == 0 ? List.of()
                : studentMapper.selectPage(keyword, clazzId, majorId, offset, size);
        return PageResult.of(total, records);
    }

    public List<Student> listByClazz(Long clazzId) {
        return studentMapper.listByClazz(clazzId);
    }

    @Transactional
    public void save(Student student) {
        if (student.getId() == null) {
            if (studentMapper.countByNo(student.getStudentNo()) > 0) {
                throw new BusinessException("学号 " + student.getStudentNo() + " 已存在");
            }
            if (student.getEnrollYear() == null) {
                student.setEnrollYear(Year.now().getValue());
            }
            studentMapper.insert(student);
        } else {
            Student old = studentMapper.findById(student.getId());
            if (old == null) {
                throw new BusinessException("学生不存在");
            }
            if (!old.getStudentNo().equals(student.getStudentNo())
                    && studentMapper.countByNo(student.getStudentNo()) > 0) {
                throw new BusinessException("学号 " + student.getStudentNo() + " 已存在");
            }
            studentMapper.update(student);
        }
    }

    @Transactional
    public void delete(Long id) {
        if (studentMapper.countScore(id) > 0) {
            throw new BusinessException("该学生已有成绩记录，不能删除");
        }
        studentMapper.deleteById(id);
    }
}
