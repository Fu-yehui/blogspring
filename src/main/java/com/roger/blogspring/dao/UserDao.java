package com.roger.blogspring.dao;


import com.roger.blogspring.dto.RegistrationInfoDto;
import com.roger.blogspring.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface UserDao {

    public User getUserByUsername(@Param("username")String username);
    public User getUserByEmail(@Param("email")String email);
    public User getUserByIdentifier(@Param("identifier")String identifier);
    public User getUserById(@Param("id")Long id);

    public void save(User user);

    public void updateProfile(User user);
    public void updatePassword(User user);

    public Set<User> queryUserByIds( @Param("ids")Set<Long> ids);

}
