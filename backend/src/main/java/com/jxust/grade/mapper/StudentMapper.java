package com.jxust.grade.mapper;

import com.jxust.grade.entity.Student;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 学生持久层
 */
@Mapper
public interface StudentMapper {

    String BASE_SQL = "SELECT s.id, s.student_no, s.name, s.gender, s.clazz_id, s.phone, "
            + "s.enroll_year, s.status, c.name AS clazz_name, m.name AS major_name, "
            + "d.name AS department_name "
            + "FROM student s LEFT JOIN clazz c ON s.clazz_id = c.id "
            + "LEFT JOIN major m ON c.major_id = m.id "
            + "LEFT JOIN department d ON m.department_id = d.id ";

    @Select("<script>" + BASE_SQL
            + "<where>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (s.student_no LIKE CONCAT('%', #{keyword}, '%') OR s.name LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + "<if test=\"clazzId != null\"> AND s.clazz_id = #{clazzId} </if>"
            + "<if test=\"majorId != null\"> AND m.id = #{majorId} </if>"
            + "</where> ORDER BY s.student_no LIMIT #{offset}, #{size}</script>")
    List<Student> selectPage(@Param("keyword") String keyword,
                             @Param("clazzId") Long clazzId,
                             @Param("majorId") Long majorId,
                             @Param("offset") int offset,
                             @Param("size") int size);

    @Select("<script>SELECT COUNT(*) FROM student s LEFT JOIN clazz c ON s.clazz_id = c.id "
            + "LEFT JOIN major m ON c.major_id = m.id "
            + "<where>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (s.student_no LIKE CONCAT('%', #{keyword}, '%') OR s.name LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + "<if test=\"clazzId != null\"> AND s.clazz_id = #{clazzId} </if>"
            + "<if test=\"majorId != null\"> AND m.id = #{majorId} </if>"
            + "</where></script>")
    long countPage(@Param("keyword") String keyword,
                   @Param("clazzId") Long clazzId,
                   @Param("majorId") Long majorId);

    @Select(BASE_SQL + "WHERE s.id = #{id}")
    Student findById(@Param("id") Long id);

    @Select("SELECT s.id, s.student_no, s.name, s.gender, s.clazz_id, s.phone, s.enroll_year, s.status "
            + "FROM student s WHERE s.clazz_id = #{clazzId} ORDER BY s.student_no")
    List<Student> listByClazz(@Param("clazzId") Long clazzId);

    @Select("SELECT COUNT(*) FROM student WHERE student_no = #{studentNo}")
    int countByNo(@Param("studentNo") String studentNo);

    @Insert("INSERT INTO student(student_no, name, gender, clazz_id, phone, enroll_year, status) "
            + "VALUES(#{studentNo}, #{name}, #{gender}, #{clazzId}, #{phone}, #{enrollYear}, 1)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Student student);

    @Update("UPDATE student SET student_no = #{studentNo}, name = #{name}, gender = #{gender}, "
            + "clazz_id = #{clazzId}, phone = #{phone}, enroll_year = #{enrollYear} WHERE id = #{id}")
    int update(Student student);

    @Delete("DELETE FROM student WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM score WHERE student_id = #{studentId}")
    int countScore(@Param("studentId") Long studentId);
}
