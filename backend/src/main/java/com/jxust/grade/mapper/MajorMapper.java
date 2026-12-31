package com.jxust.grade.mapper;

import com.jxust.grade.entity.Major;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 专业持久层
 */
@Mapper
public interface MajorMapper {

    @Select("SELECT m.id, m.name, m.code, m.department_id, d.name AS department_name "
            + "FROM major m LEFT JOIN department d ON m.department_id = d.id ORDER BY m.id")
    List<Major> listAll();

    @Select("SELECT m.id, m.name, m.code, m.department_id, d.name AS department_name "
            + "FROM major m LEFT JOIN department d ON m.department_id = d.id WHERE m.id = #{id}")
    Major findById(@Param("id") Long id);

    @Insert("INSERT INTO major(name, code, department_id) VALUES(#{name}, #{code}, #{departmentId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Major major);

    @Update("UPDATE major SET name = #{name}, code = #{code}, department_id = #{departmentId} WHERE id = #{id}")
    int update(Major major);

    @Delete("DELETE FROM major WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM major WHERE department_id = #{departmentId}")
    int countByDepartment(@Param("departmentId") Long departmentId);

    @Select("SELECT COUNT(*) FROM clazz WHERE major_id = #{majorId}")
    int countClazzByMajor(@Param("majorId") Long majorId);
}
