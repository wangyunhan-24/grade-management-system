package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.mapper.OfferingMapper;
import com.jxust.grade.mapper.ScoreMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 开课管理服务
 */
@Service
public class OfferingService {

    public OfferingService(OfferingMapper offeringMapper, ScoreMapper scoreMapper) {
        this.offeringMapper = offeringMapper;
        this.scoreMapper = scoreMapper;
    }

    private final OfferingMapper offeringMapper;
    private final ScoreMapper scoreMapper;

    public PageResult<CourseOffering> page(Long teacherId, Long clazzId, String semester,
                                           String keyword, int page, int size) {
        int offset = Math.max(page - 1, 0) * size;
        long total = offeringMapper.countPage(teacherId, clazzId, semester, keyword);
        List<CourseOffering> records = total == 0 ? List.of()
                : offeringMapper.selectPage(teacherId, clazzId, semester, keyword, offset, size);
        return PageResult.of(total, records);
    }

    public CourseOffering getById(Long id) {
        CourseOffering offering = offeringMapper.findById(id);
        if (offering == null) {
            throw new BusinessException("开课记录不存在");
        }
        return offering;
    }

    @Transactional
    public void create(CourseOffering offering) {
        if (offering.getCourseId() == null || offering.getTeacherId() == null
                || offering.getClazzId() == null) {
            throw new BusinessException("课程、教师、班级均不能为空");
        }
        if (offering.getSemester() == null || offering.getSemester().isBlank()) {
            throw new BusinessException("学期不能为空");
        }
        if (offeringMapper.countSame(offering.getCourseId(), offering.getClazzId(),
                offering.getSemester()) > 0) {
            throw new BusinessException("该班级本学期已开设此课程");
        }
        if (offering.getExamType() == null || offering.getExamType().isBlank()) {
            offering.setExamType("考试");
        }
        offeringMapper.insert(offering);
    }

    @Transactional
    public void delete(Long id) {
        if (scoreMapper.countByOffering(id) > 0) {
            throw new BusinessException("该开课记录已录入成绩，不能删除");
        }
        offeringMapper.deleteById(id);
    }

    /**
     * 管理员退回成绩，把已提交的开课记录改回待录入，已录入的成绩保留
     */
    @Transactional
    public void reopen(Long id) {
        CourseOffering offering = getById(id);
        if (offering.getStatus() == null || offering.getStatus() != 1) {
            throw new BusinessException("该开课记录还没有提交成绩，不需要退回");
        }
        offeringMapper.updateStatus(id, 0);
    }

    public List<String> listSemesters() {
        return offeringMapper.listSemesters();
    }

    /**
     * 变更开课状态，0 为未提交，1 为已提交
     */
    @Transactional
    public void changeStatus(Long id, Integer status) {
        offeringMapper.updateStatus(id, status);
    }
}
