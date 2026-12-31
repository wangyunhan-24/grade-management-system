package com.jxust.grade.mapper;

import com.jxust.grade.entity.Score;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

/**
 * 成绩持久层
 */
@Mapper
public interface ScoreMapper {

    @Select("SELECT s.id AS student_id, s.student_no, s.name AS student_name, s.clazz_id, "
            + "sc.id, sc.usual_score, sc.exam_score, sc.total_score, sc.grade_point, sc.remark, sc.update_time "
            + "FROM course_offering o "
            + "JOIN student s ON s.clazz_id = o.clazz_id "
            + "LEFT JOIN score sc ON sc.offering_id = o.id AND sc.student_id = s.id "
            + "WHERE o.id = #{offeringId} ORDER BY s.student_no")
    List<Score> listByOffering(@Param("offeringId") Long offeringId);

    @Select("SELECT id, offering_id, student_id, usual_score, exam_score, total_score, "
            + "grade_point, remark, update_time FROM score "
            + "WHERE offering_id = #{offeringId} AND student_id = #{studentId}")
    Score findByOfferingAndStudent(@Param("offeringId") Long offeringId,
                                   @Param("studentId") Long studentId);

    @Insert("INSERT INTO score(offering_id, student_id, usual_score, exam_score, total_score, "
            + "grade_point, remark, update_time) VALUES(#{offeringId}, #{studentId}, #{usualScore}, "
            + "#{examScore}, #{totalScore}, #{gradePoint}, #{remark}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Score score);

    @Update("UPDATE score SET usual_score = #{usualScore}, exam_score = #{examScore}, "
            + "total_score = #{totalScore}, grade_point = #{gradePoint}, remark = #{remark}, "
            + "update_time = NOW() WHERE id = #{id}")
    int update(Score score);

    @Select("<script>SELECT sc.id, sc.offering_id, sc.student_id, sc.usual_score, sc.exam_score, "
            + "sc.total_score, sc.grade_point, sc.remark, sc.update_time, c.course_no, "
            + "c.name AS course_name, c.credit, o.semester, t.name AS teacher_name "
            + "FROM score sc JOIN course_offering o ON sc.offering_id = o.id "
            + "JOIN course c ON o.course_id = c.id JOIN teacher t ON o.teacher_id = t.id "
            + "WHERE sc.student_id = #{studentId} "
            + "<if test=\"semester != null and semester != ''\"> AND o.semester = #{semester} </if>"
            + " ORDER BY o.semester DESC, c.course_no</script>")
    List<Score> listByStudent(@Param("studentId") Long studentId, @Param("semester") String semester);

    @Select("SELECT COUNT(*) FROM score WHERE offering_id = #{offeringId}")
    int countByOffering(@Param("offeringId") Long offeringId);

    @Select("SELECT ROUND(AVG(total_score), 1) FROM score WHERE offering_id = #{offeringId} "
            + "AND total_score IS NOT NULL")
    BigDecimal avgByOffering(@Param("offeringId") Long offeringId);
}
