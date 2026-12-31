package com.jxust.grade.mapper;

import com.jxust.grade.entity.Department;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 院系持久层
 */
@Mapper
public interface DepartmentMapper {

    @Select("SELECT id, name, code FROM department ORDER BY id")
    List<Department> listAll();

    @Select("SELECT id, name, code FROM department WHERE id = #{id}")
    Department findById(@Param("id") Long id);

    @Insert("INSERT INTO department(name, code) VALUES(#{name}, #{code})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Department department);

    @Update("UPDATE department SET name = #{name}, code = #{code} WHERE id = #{id}")
    int update(Department department);

    @Delete("DELETE FROM department WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
