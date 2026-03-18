package com.hanlai.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hanlai.dao.UserDao;
import com.hanlai.entity.User;
import com.hanlai.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceimpl implements IUserService {

    @Resource
    private UserDao userDao;

    @Override
    public List<User> findAll() {
        return userDao.findAll();
    }

    @Override
    public User findById(Integer id) {
        return userDao.findById(id);
    }

    @Override
    public void insert(User user) {
        userDao.insert(user);
    }

    @Override
    public void update(User user) {
        userDao.update(user);
    }

    @Override
    public void delete(Integer[] ids) {
        for(Integer id : ids){
            userDao.delete(id);
        }
    }

    @Override
    public PageInfo<User> findPage(Integer pageNum, Integer pageSize, String username) {
        //设置分页参数
        PageHelper.startPage(pageNum, pageSize);

        List<User> userList;
        //如果username不为空，进行模糊查询(查询用户名中包含username的用户)
        if(username != null && !username.isEmpty()){//先非空判断
            userList = userDao.findByUsername(username);
        }else{//如果username为空，查询所有用户
            userList = userDao.findAll();
        }

        PageInfo<User> userPageInfo = new PageInfo<>(userList);
        return userPageInfo;
    }
}
