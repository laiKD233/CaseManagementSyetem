package com.hanlai.service;

import com.github.pagehelper.PageInfo;
import com.hanlai.entity.User;

import java.util.List;

public interface IUserService {
    //接口里的方法都是public abstract的,可以省略不写
    //查询所有用户
    List<User> findAll();
    //根据id查询用户
    User findById(Integer id);
    //新增用户
    void insert(User user);
    //修改用户
    void update(User user);
    //批量删除用户
    void delete(Integer[] ids);
    //分页查询用户
    PageInfo<User> findPage(Integer pageNum, Integer pageSize, String username);
}
