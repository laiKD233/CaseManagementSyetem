package com.hanlai.dao;

import com.hanlai.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserDao {

    //查询所有用户
    //  在xml里定义之后，这里就可以省略了，直接调用即可
    //@Select("Select * from users")
    List<User> findAll();

    //根据id查询用户
    @Select("Select * from users where id = #{id}")
    User findById(Integer id);

    //新增用户
    @Insert("Insert into users (id,username,password, name, role, department_id, phone, email, specialty, bio) " +
            "values (#{id}, #{username}, #{password}, #{name}, #{role}, #{departmentId}, #{phone}, #{email}, #{specialty}, #{bio})")
    void insert(User user);

    //修改用户
    @Update("Update users set username = #{username}, password = #{password}, name = #{name}, role = #{role}, " +
            "department_id = #{departmentId}, phone = #{phone}, email = #{email}, specialty = #{specialty}, bio = #{bio} " +
            "where id = #{id}")
    void update(User user);

    //删除用户
    @Delete("Delete from users where id = #{id}")
    void delete(Integer id);

    //根据用户名模糊查询用户(可能有名字相同的用户，所以返回的是一个list)
    @Select("select * from users where username like concat('%',#{username},'%')")
    List<User> findByUsername(@Param("username") String username);
    //@Param是mybatis的注解，
    // 用于指定参数的名称，防止参数名与SQL语句中的参数名不一致,这里可以省略不写，因为参数名和SQL语句中的参数名一致
}
