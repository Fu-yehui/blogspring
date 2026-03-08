package com.roger.blogspring.controller;

import com.roger.blogspring.dto.LoginInfoDto;
import com.roger.blogspring.dto.Result;
import com.roger.blogspring.dto.UserDto;
import com.roger.blogspring.util.JwtUtil;
import com.roger.blogspring.vo.UserVo;
import com.roger.blogspring.entity.User;
import com.roger.blogspring.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

import static com.roger.blogspring.constant.ErrorCode.TOKEN_EXPIRED;

@Slf4j
@RestController
@RequestMapping("/auth")
@PropertySource("classpath:jwt.properties")
public class AuthController {
    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;
    @Value("${jwt.expiration}")
    private Long expiration;


    @RequestMapping(value = "/login", method = RequestMethod.POST,consumes = "application/json")
    public Result<Map<String,Object>> login(@RequestBody @Validated LoginInfoDto loginInfoDto){
        UserDto user= userService.getUserByIdentifier(loginInfoDto);
        String token = jwtUtil.generateToken(user.getUsername(),user.getId(), user.getRole());
        Map<String,Object> responseData = new HashMap<>();
        responseData.put("token",token);
        responseData.put("user",user);
        responseData.put("expiration",expiration);
        return Result.success("登入成功",responseData);
    }
    @RequestMapping(value = "/logout/{username}", method = RequestMethod.POST,consumes = "application/json")
    public Result<UserDto> logout(@PathVariable String username){

        //去除token
        return Result.success("登出成功",null);
    }

    /**
     * 刷新 Token
     */
    @RequestMapping(value = "/refreshToken", method = RequestMethod.GET)
    public Result<Map<String, Object>> refresh(HttpServletRequest request) {
        String token = getTokenFromRequest(request);

        if (token != null && jwtUtil.validateToken(token)) {
            String username = jwtUtil.getUsernameFromToken(token);
            Long userId = jwtUtil.getUserIdFromToken(token);
            String role = jwtUtil.getRoleFromToken(token);

            // 生成新的 Token
            String newToken = jwtUtil.generateToken(username, userId, role);

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("token", newToken);
            responseData.put("expiration", expiration);

            return Result.success("Token 刷新成功", responseData);
        }
        return Result.error(TOKEN_EXPIRED.getCode(),TOKEN_EXPIRED.getMsg());
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}


