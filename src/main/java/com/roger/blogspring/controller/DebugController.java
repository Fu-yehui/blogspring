package com.roger.blogspring.controller;

import com.roger.blogspring.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/debug")
public class DebugController {
    
    @GetMapping("/auth")
    public Map<String, Object> debugAuth() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> result = new HashMap<>();
        
        if (auth != null) {
            result.put("authenticated", auth.isAuthenticated());
            result.put("name", auth.getName());
            result.put("principal_type", auth.getPrincipal().getClass().getName());
            result.put("principal", auth.getPrincipal().toString());
            
            if (auth.getPrincipal() instanceof User) {
                User user = (User) auth.getPrincipal();
                result.put("user_id", user.getId());
                result.put("user_username", user.getUsername());
            }
            
            result.put("authorities", auth.getAuthorities());
        } else {
            result.put("authenticated", false);
        }
        
        return result;
    }
}
