package com.sanley.coronavirus.controller;/*
Created by shkstart on 2020/3/16.
*/


import com.github.pagehelper.PageInfo;
import com.sanley.coronavirus.entity.Cure;
import com.sanley.coronavirus.entity.User;
import com.sanley.coronavirus.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigInteger;
import java.util.List;

@Controller
public class UserController {
    @Autowired
    UserService userService;

    @RequestMapping(value = "/manager/list" ,method = RequestMethod.GET)
    public String list(Model model, @RequestParam(name="page",required = true,defaultValue = "1")int page, @RequestParam(name="size",required=true,defaultValue = "25") int size){
        List<User> users = userService.findAll(page, size);
        PageInfo<User> pageInfo=new PageInfo(users);
        model.addAttribute("pageInfo",pageInfo);
        return "managerlist";
    }

    //跳转添加页面
    @RequestMapping(value = "/manager/toAdd")
    public String toAdd(){
        return "managerAdd";
    }

    //添加管理员功能
    @RequestMapping(value = "/manager/add",method = RequestMethod.POST)
    public String add(@RequestParam("username")String username, @RequestParam("name")String name,
                      @RequestParam("password")String password, @RequestParam("unit")String unit,
                      @RequestParam("phone") BigInteger phone, @RequestParam("supermanager")char supermanager){
        //校验电话格式：11位数字，以1开头
        String phoneStr = phone.toString();
        if (!phoneStr.matches("^1\\d{10}$")){
            return "redirect:/manager/toAdd?error=phone"; // 跳回添加页面并显示错误
        }
        
        //校验username不能为空且长度不超过10个字符
        if (username == null || username.trim().isEmpty() || username.length() > 10){
            return "redirect:/manager/toAdd?error=username"; // 跳回添加页面并显示错误
        }
        
        //校验username是否已存在
        User existingUser = userService.findByUsername(username);
        if (existingUser != null){
            return "redirect:/manager/toAdd?error=usernameExists"; // 跳回添加页面并显示错误
        }
        
        //校验password只能由字母和数字组成，且长度不超过15位
        if (!password.matches("^[a-zA-Z0-9]{1,15}$")){
            return "redirect:/manager/toAdd?error=password"; // 跳回添加页面并显示错误
        }
        
        BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
        //加密密码
        String pwd=bCryptPasswordEncoder.encode(password);
        User user=new User().setName(name).setPassword(pwd).setUsername(username).setPhone(phone).setUnit(unit);
        System.out.println(user);
        //添加用户
        userService.addUser(user);
        //找到id
        int id = userService.findByUsername(user.getUsername()).getId();
        //添加普通权限
        userService.addUserRole(id);
        //添加超级管理员权限
        if ("是".equals(supermanager)){
            userService.addAdminRole(id);
        }
        return "redirect:/manager/list";
    }

    //升级权限
    @RequestMapping("/manager/toSuper/{id}")
    public String toSuper(@PathVariable("id")int id){
        userService.addAdminRole(id);
        return "redirect:/manager/list";
    }
    //删除用户
    @RequestMapping("/manager/delete/{id}")
    public String delete(@PathVariable("id")int id){
        userService.deleteUser(id);
        return "redirect:/manager/list";
    }
    
    //跳转编辑页面
    @RequestMapping(value = "/manager/toEdit/{id}")
    public String toEdit(@PathVariable("id")int id, Model model){
        User user = userService.findByUsername(userService.findAll(1, 1000).stream().filter(u -> u.getId() == id).findFirst().get().getUsername());
        model.addAttribute("user", user);
        return "managerEdit";
    }
    
    //更新用户信息
    @RequestMapping(value = "/manager/update", method = RequestMethod.POST)
    public String update(@RequestParam("id")int id, @RequestParam("username")String username, @RequestParam("name")String name,
                       @RequestParam("phone")BigInteger phone, @RequestParam("unit")String unit){
        //校验电话格式：11位数字，以1开头
        String phoneStr = phone.toString();
        if (!phoneStr.matches("^1\\d{10}$")){
            return "redirect:/manager/toEdit/" + id + "?error=phone"; // 跳回编辑页面并显示错误
        }
        
        //校验username不能为空且长度不超过10个字符
        if (username == null || username.trim().isEmpty() || username.length() > 10){
            return "redirect:/manager/toEdit/" + id + "?error=username"; // 跳回编辑页面并显示错误
        }
        
        //校验username是否已存在（排除当前用户）
        User existingUser = userService.findByUsername(username);
        if (existingUser != null && existingUser.getId() != id){
            return "redirect:/manager/toEdit/" + id + "?error=usernameExists"; // 跳回编辑页面并显示错误
        }
        
        User user = new User().setId(id).setName(name).setUsername(username).setPhone(phone).setUnit(unit);
        userService.updateUser(user);
        return "redirect:/manager/list";
    }

}
