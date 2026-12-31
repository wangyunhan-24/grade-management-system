package com.jxust.grade.mapper;

import com.jxust.grade.entity.Course;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 课程持久层
 */
@Mapper
public interface CourseMapper {

    String BASE_SQL = "SELECT c.id, c.course_no, c.name, c.credit, c.hours, c.course_type, "
            + "c.department_id, d.name AS department_name FROM course c "
            + "LEFT JOIN department d ON c.department_id = d.id ";

    @Select("<script>" + BASE_SQL
            + "<where>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (c.course_no LIKE CONCAT('%', #{keyword}, '%') OR c.name LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + "<if test=\"courseType != null and courseType != ''\"> AND c.course_type = #{courseType} </if>"
            + "</where> ORDER BY c.course_no LIMIT #{offset}, #{size}</script>")
    List<Course> selectPage(@Param("keyword") String keyword,
                            @Param("courseType") String courseType,
                            @Param("offset") int offset,
                            @Param("size") int size);

    @Select("<script>SELECT COUNT(*) FROM course c "
            + "<where>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (c.course_no LIKE CONCAT('%', #{keyword}, '%') OR c.name LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + "<if test=\"courseType != null and courseType != ''\"> AND c.course_type = #{courseType} </if>"
            + "</where></script>")
    long countPage(@Param("keyword") String keyword, @Param("courseType") String courseType);

    @Select(BASE_SQL + "ORDER BY c.course_no")
    List<Course> listAll();

    @Select(BASE_SQL + "WHERE c.id = #{id}")
    Course findById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM course WHERE course_no = #{courseNo}")
    int countByNo(@Param("courseNo") String courseNo);

    @Insert("INSERT INTO course(course_no, name, credit, hours, course_type, department_id) "
            + "VALUES(#{courseNo}, #{name}, #{credit}, #{hours}, #{courseType}, #{departmentId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Course course);

    @Update("UPDATE course SET course_no = #{courseNo}, name = #{name}, credit = #{credit}, "
            + "hours = #{hours}, course_type = #{courseType}, department_id = #{departmentId} WHERE id = #{id}")
    int update(Course course);

    @Delete("DELETE FROM course WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM course_offering WHERE course_id = #{courseId}")
    int countOffering(@Param("courseId") Long courseId);
}
