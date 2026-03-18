package com.hanlai.controller;

import com.github.pagehelper.PageInfo;
import com.hanlai.entity.User;
import com.hanlai.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController //@Controller + @ResponseBody，表示该类是一个控制器类，并且所有方法的返回值都会被自动转换为 JSON 格式
@RequestMapping("/user")//统一的请求前缀,方便管理
public class UserController {

    @Resource
    private IUserService userService;

    @GetMapping("/findAll")
    public List<User> findAll(){
        return userService.findAll();
    }

    @GetMapping("/findById")
    public User findById(@RequestParam Integer id){
        return userService.findById(id);
    }

    @PostMapping("/insert")
    public boolean insert(@RequestBody User user){
        userService.insert(user);
        return true;
    }

    @PutMapping("/update")
    public boolean update(@RequestBody User user){
        userService.update(user);
        return true;
    }

    @DeleteMapping("/delete")
    public boolean delete(@RequestBody Integer[] ids){
        userService.delete(ids);
        return true;
    }

    /**
     * 查询 没有对数据库中的数据进行修改操作 通常情况下使用get，，例外：查询很多条数据，使用post
     * PageInfo对象主要用来封装和管理分页信息，方便在不同模块之间传递分页相关数据。
     * 在处理大量数据时，分页展示是常见需求，比如在 Web 应用程序中显示数据库中的大量用户列表、文章列表等
     */
    @GetMapping("/findPage")
    public PageInfo<User> findPage(
            @RequestParam(name ="pageNum", defaultValue = "1") Integer pageNum, //默认值为1，即初始在第一页
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, //默认值为10，即每页显示10条数据
            @RequestParam(name = "username", defaultValue = "") String username //默认值为空字符串，即不进行模糊查询
    ){
        return userService.findPage(pageNum, pageSize, username);
    }


}
