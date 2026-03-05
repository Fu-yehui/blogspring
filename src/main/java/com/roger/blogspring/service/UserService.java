package com.roger.blogspring.service;

import com.roger.blogspring.dto.LoginInfoDto;
import com.roger.blogspring.dto.PasswordDto;
import com.roger.blogspring.dto.RegistrationInfoDto;
import com.roger.blogspring.dto.UserDto;
import com.roger.blogspring.entity.User;

public interface UserService {
    public UserDto getUserByIdentifier(LoginInfoDto loginInfoDto);
    public void save(RegistrationInfoDto registrationInfoDto);

    public UserDto getProfile(String username);

    public UserDto updateProfile(UserDto userDto);
    public void updatePassword(PasswordDto passwordDto);


}
