package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.LoginUser;
import com.jxust.grade.dto.ScoreBatchDTO;
import com.jxust.grade.dto.ScoreItemDTO;
import com.jxust.grade.entity.CourseOffering;
import com.jxust.grade.entity.Score;
import com.jxust.grade.mapper.ScoreMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 成绩录入与查询服务
 */
@Service
public class ScoreService {

    public ScoreService(ScoreMapper scoreMapper, OfferingService offeringService) {
        this.scoreMapper = scoreMapper;
        this.offeringService = offeringService;
    }

    private static final BigDecimal USUAL_WEIGHT = new BigDecimal("0.3");
    private static final BigDecimal EXAM_WEIGHT = new BigDecimal("0.7");
    private static final BigDecimal PASS_LINE = new BigDecimal("60");
    private static final BigDecimal FULL_SCORE = new BigDecimal("100");
    private static final BigDecimal MAX_POINT = new BigDecimal("5.0");

    private final ScoreMapper scoreMapper;
    private final OfferingService offeringService;

    /**
     * 查询某次开课下全班学生的成绩，未录入的成绩为空
     */
    public List<Score> listByOffering(Long offeringId, LoginUser user) {
        CourseOffering offering = offeringService.getById(offeringId);
        checkOwner(offering, user);
        return scoreMapper.listByOffering(offeringId);
    }

    /**
     * 批量保存成绩，总评按平时 30%、期末 70% 计算，绩点按五级制折算
     */
    @Transactional
    public int saveBatch(ScoreBatchDTO dto, LoginUser user) {
        CourseOffering offering = offeringService.getById(dto.getOfferingId());
        checkOwner(offering, user);
        if (offering.getStatus() != null && offering.getStatus() == 1) {
            throw new BusinessException("成绩已提交，不能再修改");
        }
        int count = 0;
        for (ScoreItemDTO item : dto.getItems()) {
            if (item.getStudentId() == null) {
                continue;
            }
            if (item.getUsualScore() == null || item.getExamScore() == null) {
                throw new BusinessException("平时成绩和期末成绩都需要填写");
            }
            checkRange(item.getUsualScore(), "平时成绩");
            checkRange(item.getExamScore(), "期末成绩");
            BigDecimal total = calculateTotal(item.getUsualScore(), item.getExamScore());
            BigDecimal point = calculatePoint(total);

            Score exist = scoreMapper.findByOfferingAndStudent(dto.getOfferingId(), item.getStudentId());
            Score score = new Score();
            score.setOfferingId(dto.getOfferingId());
            score.setStudentId(item.getStudentId());
            score.setUsualScore(item.getUsualScore());
            score.setExamScore(item.getExamScore());
            score.setTotalScore(total);
            score.setGradePoint(point);
            score.setRemark(item.getRemark());
            if (exist == null) {
                scoreMapper.insert(score);
            } else {
                score.setId(exist.getId());
                scoreMapper.update(score);
            }
            count++;
        }
        return count;
    }

    /**
     * 提交成绩，提交后成绩锁定
     */
    @Transactional
    public void submit(Long offeringId, LoginUser user) {
        CourseOffering offering = offeringService.getById(offeringId);
        checkOwner(offering, user);
        if (offering.getStatus() != null && offering.getStatus() == 1) {
            throw new BusinessException("成绩已经提交过了");
        }
        int scored = scoreMapper.countByOffering(offeringId);
        if (scored == 0) {
            throw new BusinessException("还没有录入任何成绩");
        }
        offeringService.changeStatus(offeringId, 1);
    }

    public List<Score> listByStudent(Long studentId, String semester) {
        return scoreMapper.listByStudent(studentId, semester);
    }

    private void checkOwner(CourseOffering offering, LoginUser user) {
        if ("TEACHER".equals(user.getRole())
                && !offering.getTeacherId().equals(user.getRefId())) {
            throw new BusinessException(403, "只能操作自己任教的课程");
        }
        if ("STUDENT".equals(user.getRole())) {
            throw new BusinessException(403, "学生无权访问该功能");
        }
    }

    private void checkRange(BigDecimal value, String label) {
        if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(FULL_SCORE) > 0) {
            throw new BusinessException(label + "需在 0 到 100 之间");
        }
    }

    private BigDecimal calculateTotal(BigDecimal usual, BigDecimal exam) {
        return usual.multiply(USUAL_WEIGHT).add(exam.multiply(EXAM_WEIGHT))
                .setScale(1, RoundingMode.HALF_UP);
    }

    private BigDecimal calculatePoint(BigDecimal total) {
        if (total.compareTo(PASS_LINE) < 0) {
            return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        }
        BigDecimal point = total.subtract(new BigDecimal("50"))
                .divide(new BigDecimal("10"), 1, RoundingMode.HALF_UP);
        return point.compareTo(MAX_POINT) > 0 ? MAX_POINT : point;
    }
}
