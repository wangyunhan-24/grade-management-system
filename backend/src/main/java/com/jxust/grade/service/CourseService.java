package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.Course;
import com.jxust.grade.mapper.CourseMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 课程管理服务
 */
@Service
public class CourseService {

    public CourseService(CourseMapper courseMapper) {
        this.courseMapper = courseMapper;
    }

    private final CourseMapper courseMapper;

    public PageResult<Course> page(String keyword, String courseType, int page, int size) {
        int offset = Math.max(page - 1, 0) * size;
        long total = courseMapper.countPage(keyword, courseType);
        List<Course> records = total == 0 ? List.of()
                : courseMapper.selectPage(keyword, courseType, offset, size);
        return PageResult.of(total, records);
    }

    public List<Course> listAll() {
        return courseMapper.listAll();
    }

    @Transactional
    public void save(Course course) {
        if (course.getCredit() == null || course.getCredit().signum() <= 0) {
            throw new BusinessException("学分必须大于 0");
        }
        if (course.getId() == null) {
            if (courseMapper.countByNo(course.getCourseNo()) > 0) {
                throw new BusinessException("课程编号 " + course.getCourseNo() + " 已存在");
            }
            courseMapper.insert(course);
        } else {
            Course old = courseMapper.findById(course.getId());
            if (old == null) {
                throw new BusinessException("课程不存在");
            }
            if (!old.getCourseNo().equals(course.getCourseNo())
                    && courseMapper.countByNo(course.getCourseNo()) > 0) {
                throw new BusinessException("课程编号 " + course.getCourseNo() + " 已存在");
            }
            courseMapper.update(course);
        }
    }

    @Transactional
    public void delete(Long id) {
        if (courseMapper.countOffering(id) > 0) {
            throw new BusinessException("该课程已有开课记录，不能删除");
        }
        courseMapper.deleteById(id);
    }
}
