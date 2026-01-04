package com.museum.controller;

import com.museum.common.Result;
import com.museum.entity.User;
import com.museum.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController//标识 RESTful 控制器
@RequestMapping("/user")//基础路径
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<?> login(@RequestBody User user) {//@RequestBody 将请求体中的 JSON 数据转为 User 对象
        User result = userService.login(user.getNickName(), user.getPassword());
        return result != null ? Result.success(result) : Result.error("用户名或密码错误");
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        User result = userService.register(user);
        return result != null ? Result.success(result) : Result.error("用户名已存在");
    }

    @GetMapping("/list")
    public Result<?> getAllUsers() {
        return Result.success(userService.getAllUsers());
    }

    @PutMapping("/update")
    public Result<?> updateUser(@RequestBody User user) {
        return Result.success(userService.updateUser(user));
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> deleteUser(@PathVariable Integer id) {//@PathVariable 用于获取 URL 中的参数
        return userService.deleteUser(id) ? Result.success(null) : Result.error("删除失败");
    }
}