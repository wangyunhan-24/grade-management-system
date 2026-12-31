package com.jxust.grade.mapper;

import com.jxust.grade.entity.Teacher;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 教师持久层
 */
@Mapper
public interface TeacherMapper {

    String BASE_SQL = "SELECT t.id, t.teacher_no, t.name, t.title, t.department_id, t.phone, "
            + "d.name AS department_name FROM teacher t "
            + "LEFT JOIN department d ON t.department_id = d.id ";

    @Select("<script>" + BASE_SQL
            + "<where>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (t.teacher_no LIKE CONCAT('%', #{keyword}, '%') OR t.name LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + "<if test=\"departmentId != null\"> AND t.department_id = #{departmentId} </if>"
            + "</where> ORDER BY t.teacher_no LIMIT #{offset}, #{size}</script>")
    List<Teacher> selectPage(@Param("keyword") String keyword,
                             @Param("departmentId") Long departmentId,
                             @Param("offset") int offset,
                             @Param("size") int size);

    @Select("<script>SELECT COUNT(*) FROM teacher t "
            + "<where>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (t.teacher_no LIKE CONCAT('%', #{keyword}, '%') OR t.name LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + "<if test=\"departmentId != null\"> AND t.department_id = #{departmentId} </if>"
            + "</where></script>")
    long countPage(@Param("keyword") String keyword, @Param("departmentId") Long departmentId);

    @Select(BASE_SQL + "ORDER BY t.teacher_no")
    List<Teacher> listAll();

    @Select(BASE_SQL + "WHERE t.id = #{id}")
    Teacher findById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM teacher WHERE teacher_no = #{teacherNo}")
    int countByNo(@Param("teacherNo") String teacherNo);

    @Insert("INSERT INTO teacher(teacher_no, name, title, department_id, phone) "
            + "VALUES(#{teacherNo}, #{name}, #{title}, #{departmentId}, #{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Teacher teacher);

    @Update("UPDATE teacher SET teacher_no = #{teacherNo}, name = #{name}, title = #{title}, "
            + "department_id = #{departmentId}, phone = #{phone} WHERE id = #{id}")
    int update(Teacher teacher);

    @Delete("DELETE FROM teacher WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM course_offering WHERE teacher_id = #{teacherId}")
    int countOffering(@Param("teacherId") Long teacherId);
}
