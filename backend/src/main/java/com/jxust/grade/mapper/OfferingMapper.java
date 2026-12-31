package com.jxust.grade.mapper;

import com.jxust.grade.entity.CourseOffering;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 开课记录持久层
 */
@Mapper
public interface OfferingMapper {

    String BASE_SQL = "SELECT o.id, o.course_id, o.teacher_id, o.clazz_id, o.semester, o.exam_type, o.status, "
            + "c.course_no, c.name AS course_name, c.credit, t.name AS teacher_name, cl.name AS clazz_name, "
            + "(SELECT COUNT(*) FROM student s WHERE s.clazz_id = o.clazz_id) AS student_count, "
            + "(SELECT ROUND(AVG(sc.total_score), 1) FROM score sc "
            + " WHERE sc.offering_id = o.id AND sc.total_score IS NOT NULL) AS avg_score, "
            + "(SELECT ROUND(SUM(CASE WHEN sc.total_score >= 60 THEN 1 ELSE 0 END) * 100 / COUNT(*), 1) "
            + " FROM score sc WHERE sc.offering_id = o.id AND sc.total_score IS NOT NULL) AS pass_rate "
            + "FROM course_offering o "
            + "JOIN course c ON o.course_id = c.id "
            + "JOIN teacher t ON o.teacher_id = t.id "
            + "JOIN clazz cl ON o.clazz_id = cl.id ";

    @Select("<script>" + BASE_SQL
            + "<where>"
            + "<if test=\"teacherId != null\"> AND o.teacher_id = #{teacherId} </if>"
            + "<if test=\"clazzId != null\"> AND o.clazz_id = #{clazzId} </if>"
            + "<if test=\"semester != null and semester != ''\"> AND o.semester = #{semester} </if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (c.name LIKE CONCAT('%', #{keyword}, '%') OR t.name LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + "</where> ORDER BY o.semester DESC, o.id DESC LIMIT #{offset}, #{size}</script>")
    List<CourseOffering> selectPage(@Param("teacherId") Long teacherId,
                                    @Param("clazzId") Long clazzId,
                                    @Param("semester") String semester,
                                    @Param("keyword") String keyword,
                                    @Param("offset") int offset,
                                    @Param("size") int size);

    @Select("<script>SELECT COUNT(*) FROM course_offering o "
            + "JOIN course c ON o.course_id = c.id JOIN teacher t ON o.teacher_id = t.id "
            + "<where>"
            + "<if test=\"teacherId != null\"> AND o.teacher_id = #{teacherId} </if>"
            + "<if test=\"clazzId != null\"> AND o.clazz_id = #{clazzId} </if>"
            + "<if test=\"semester != null and semester != ''\"> AND o.semester = #{semester} </if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (c.name LIKE CONCAT('%', #{keyword}, '%') OR t.name LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + "</where></script>")
    long countPage(@Param("teacherId") Long teacherId,
                   @Param("clazzId") Long clazzId,
                   @Param("semester") String semester,
                   @Param("keyword") String keyword);

    @Select(BASE_SQL + "WHERE o.id = #{id}")
    CourseOffering findById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM course_offering WHERE course_id = #{courseId} "
            + "AND clazz_id = #{clazzId} AND semester = #{semester}")
    int countSame(@Param("courseId") Long courseId,
                  @Param("clazzId") Long clazzId,
                  @Param("semester") String semester);

    @Insert("INSERT INTO course_offering(course_id, teacher_id, clazz_id, semester, exam_type, status) "
            + "VALUES(#{courseId}, #{teacherId}, #{clazzId}, #{semester}, #{examType}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CourseOffering offering);

    @Update("UPDATE course_offering SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Delete("DELETE FROM course_offering WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT DISTINCT semester FROM course_offering ORDER BY semester DESC")
    List<String> listSemesters();
}
