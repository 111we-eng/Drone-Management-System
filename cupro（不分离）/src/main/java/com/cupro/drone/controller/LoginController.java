package com.cupro.drone.controller;

import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @GetMapping("/login")
    public String loginPage() {
        logger.info("访问登录页面");
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, Model model) {
        logger.info("尝试登录，用户名: {}", username);
        try {
            UsernamePasswordToken token = new UsernamePasswordToken(username, password);
            Subject subject = SecurityUtils.getSubject();
            logger.info("获取Subject成功");
            subject.login(token);
            logger.info("登录成功，用户名: {}", username);
            return "redirect:/drone/list";
        } catch (AuthenticationException e) {
            logger.error("登录失败，用户名: {}, 错误: {}", username, e.getMessage());
            model.addAttribute("error", "用户名或密码错误");
            return "login";
        } catch (Exception e) {
            logger.error("登录异常，用户名: {}, 错误: {}", username, e.getMessage(), e);
            model.addAttribute("error", "登录异常: " + e.getMessage());
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout() {
        Subject subject = SecurityUtils.getSubject();
        subject.logout();
        return "redirect:/login";
    }

    @GetMapping("/unauthorized")
    public String unauthorized() {
        return "unauthorized";
    }
}
