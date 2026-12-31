package com.jxust.grade.mapper;

import com.jxust.grade.entity.Clazz;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 班级持久层
 */
@Mapper
public interface ClazzMapper {

    String BASE_SQL = "SELECT c.id, c.name, c.grade_year, c.major_id, m.name AS major_name, "
            + "d.name AS department_name, "
            + "(SELECT COUNT(*) FROM student s WHERE s.clazz_id = c.id) AS student_count "
            + "FROM clazz c LEFT JOIN major m ON c.major_id = m.id "
            + "LEFT JOIN department d ON m.department_id = d.id ";

    @Select("<script>" + BASE_SQL
            + "<where>"
            + "<if test=\"majorId != null\"> AND c.major_id = #{majorId} </if>"
            + "<if test=\"keyword != null and keyword != ''\"> AND c.name LIKE CONCAT('%', #{keyword}, '%') </if>"
            + "</where> ORDER BY c.grade_year DESC, c.id</script>")
    List<Clazz> list(@Param("majorId") Long majorId, @Param("keyword") String keyword);

    @Select(BASE_SQL + "WHERE c.id = #{id}")
    Clazz findById(@Param("id") Long id);

    @Insert("INSERT INTO clazz(name, grade_year, major_id) VALUES(#{name}, #{gradeYear}, #{majorId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Clazz clazz);

    @Update("UPDATE clazz SET name = #{name}, grade_year = #{gradeYear}, major_id = #{majorId} WHERE id = #{id}")
    int update(Clazz clazz);

    @Delete("DELETE FROM clazz WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM student WHERE clazz_id = #{clazzId}")
    int countStudent(@Param("clazzId") Long clazzId);
}
