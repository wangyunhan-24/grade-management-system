package com.jxust.grade.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 成绩统计分析持久层
 */
@Mapper
public interface StatMapper {

    @Select("SELECT "
            + "(SELECT COUNT(*) FROM student) AS studentCount, "
            + "(SELECT COUNT(*) FROM teacher) AS teacherCount, "
            + "(SELECT COUNT(*) FROM course) AS courseCount, "
            + "(SELECT COUNT(*) FROM clazz) AS clazzCount, "
            + "(SELECT COUNT(*) FROM course_offering) AS offeringCount, "
            + "(SELECT ROUND(AVG(total_score), 1) FROM score WHERE total_score IS NOT NULL) AS avgScore")
    Map<String, Object> overview();

    @Select("SELECT COUNT(*) AS total, "
            + "ROUND(AVG(total_score), 1) AS avgScore, MAX(total_score) AS maxScore, "
            + "MIN(total_score) AS minScore, "
            + "ROUND(SUM(CASE WHEN total_score >= 60 THEN 1 ELSE 0 END) * 100 / COUNT(*), 1) AS passRate "
            + "FROM score WHERE offering_id = #{offeringId} AND total_score IS NOT NULL")
    Map<String, Object> offeringSummary(@Param("offeringId") Long offeringId);

    @Select("SELECT "
            + "SUM(CASE WHEN total_score >= 90 THEN 1 ELSE 0 END) AS excellent, "
            + "SUM(CASE WHEN total_score BETWEEN 80 AND 89.99 THEN 1 ELSE 0 END) AS good, "
            + "SUM(CASE WHEN total_score BETWEEN 70 AND 79.99 THEN 1 ELSE 0 END) AS middle, "
            + "SUM(CASE WHEN total_score BETWEEN 60 AND 69.99 THEN 1 ELSE 0 END) AS pass, "
            + "SUM(CASE WHEN total_score < 60 THEN 1 ELSE 0 END) AS fail "
            + "FROM score WHERE offering_id = #{offeringId} AND total_score IS NOT NULL")
    Map<String, Object> distribution(@Param("offeringId") Long offeringId);

    @Select("SELECT c.id, c.name AS clazzName, COUNT(DISTINCT s.id) AS studentCount, "
            + "ROUND(AVG(sc.total_score), 1) AS avgScore, "
            + "ROUND(AVG(sc.grade_point), 2) AS avgPoint, "
            + "ROUND(SUM(CASE WHEN sc.total_score >= 60 THEN 1 ELSE 0 END) * 100 / COUNT(sc.id), 1) AS passRate "
            + "FROM clazz c JOIN student s ON s.clazz_id = c.id "
            + "JOIN score sc ON sc.student_id = s.id "
            + "JOIN course_offering o ON sc.offering_id = o.id "
            + "WHERE o.semester = #{semester} AND sc.total_score IS NOT NULL "
            + "GROUP BY c.id, c.name ORDER BY avgScore DESC")
    List<Map<String, Object>> classRank(@Param("semester") String semester);

    @Select("SELECT m.id, m.name AS majorName, d.name AS departmentName, "
            + "COUNT(DISTINCT s.id) AS studentCount, "
            + "ROUND(AVG(sc.total_score), 1) AS avgScore, "
            + "ROUND(SUM(sc.grade_point * c.credit) / SUM(c.credit), 2) AS gpa "
            + "FROM major m JOIN department d ON m.department_id = d.id "
            + "JOIN clazz cl ON cl.major_id = m.id "
            + "JOIN student s ON s.clazz_id = cl.id "
            + "JOIN score sc ON sc.student_id = s.id "
            + "JOIN course_offering o ON sc.offering_id = o.id "
            + "JOIN course c ON o.course_id = c.id "
            + "WHERE o.semester = #{semester} AND sc.total_score IS NOT NULL "
            + "GROUP BY m.id, m.name, d.name ORDER BY gpa DESC")
    List<Map<String, Object>> majorRank(@Param("semester") String semester);

    @Select("SELECT COUNT(sc.id) AS courseCount, "
            + "IFNULL(SUM(CASE WHEN sc.total_score >= 60 THEN c.credit ELSE 0 END), 0) AS earnedCredit, "
            + "IFNULL(SUM(c.credit), 0) AS totalCredit, "
            + "ROUND(AVG(sc.total_score), 1) AS avgScore, "
            + "ROUND(SUM(sc.grade_point * c.credit) / SUM(c.credit), 2) AS gpa "
            + "FROM score sc JOIN course_offering o ON sc.offering_id = o.id "
            + "JOIN course c ON o.course_id = c.id "
            + "WHERE sc.student_id = #{studentId} AND sc.total_score IS NOT NULL")
    Map<String, Object> studentSummary(@Param("studentId") Long studentId);

    @Select("SELECT COUNT(*) + 1 FROM ("
            + " SELECT s.id, SUM(sc.grade_point * c.credit) / SUM(c.credit) AS gpa "
            + " FROM student s JOIN score sc ON sc.student_id = s.id "
            + " JOIN course_offering o ON sc.offering_id = o.id "
            + " JOIN course c ON o.course_id = c.id "
            + " WHERE s.clazz_id = (SELECT clazz_id FROM student WHERE id = #{studentId}) "
            + " AND sc.total_score IS NOT NULL GROUP BY s.id"
            + ") t WHERE t.gpa > (SELECT SUM(sc2.grade_point * c2.credit) / SUM(c2.credit) "
            + " FROM score sc2 JOIN course_offering o2 ON sc2.offering_id = o2.id "
            + " JOIN course c2 ON o2.course_id = c2.id "
            + " WHERE sc2.student_id = #{studentId} AND sc2.total_score IS NOT NULL)")
    Integer studentRank(@Param("studentId") Long studentId);

    @Select("SELECT COUNT(*) FROM student WHERE clazz_id = "
            + "(SELECT clazz_id FROM student WHERE id = #{studentId})")
    Integer classStudentCount(@Param("studentId") Long studentId);
}
