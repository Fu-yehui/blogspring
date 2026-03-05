package com.roger.blogspring.controller;

import com.roger.blogspring.dto.*;
import com.roger.blogspring.entity.User;
import com.roger.blogspring.service.UserService;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
import com.roger.blogspring.vo.UserVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
//@Api(tags = "用户管理")
public class UserController {
    @Autowired
    private UserService userService;



    @RequestMapping(value = "/register", method = RequestMethod.POST,consumes = "application/json")
    public Result register(@RequestBody @Validated RegistrationInfoDto registrationInfoDto){
         userService.save(registrationInfoDto);
        return Result.success("注册成功",null);
    }
    @RequestMapping(value = "/info/{username}", method = RequestMethod.GET)
    public Result<UserDto> info(@PathVariable String username){
        //获取用户信息
        UserDto user = userService.getProfile(username);

        return Result.success("获取用户信息成功",user);
    }
    @RequestMapping(value = "/update", method = RequestMethod.POST,consumes = "application/json")
    public Result<UserDto> info(@RequestBody @Validated UserDto userDto){
        UserDto user = userService.updateProfile(userDto);
        return Result.success("修改用户信息成功",user);
    }

    @RequestMapping(value = "/updatePassword", method = RequestMethod.POST,consumes = "application/json")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<UserDto> updatePassword(@RequestBody @Validated PasswordDto passwordDto){
        User user = (User)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        System.out.println(SecurityContextHolder.getContext().getAuthentication());
        System.out.println("当前token对象："+user.toString());
        System.out.println("修改对象： "+passwordDto.toString());
        userService.updatePassword(passwordDto);
        return Result.success("修改密码成功",null);
    }



}
