package com.roger.blogspring.service.impl;

import com.roger.blogspring.constant.ImagePath;
import com.roger.blogspring.constant.ErrorCode;
import com.roger.blogspring.dao.UserDao;
import com.roger.blogspring.dto.LoginInfoDto;
import com.roger.blogspring.dto.PasswordDto;
import com.roger.blogspring.dto.RegistrationInfoDto;
import com.roger.blogspring.dto.UserDto;
import com.roger.blogspring.entity.User;
import com.roger.blogspring.exception.UserException;
import com.roger.blogspring.service.UserService;
import com.roger.blogspring.util.ImageUtil;
import com.roger.blogspring.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

import com.roger.blogspring.util.DateUtil;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserDao userDao;


    private UserDto buildUserDto(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setUsername(user.getUsername());
        userDto.setEmail(user.getEmail());
        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            userDto.setAvatar(ImageUtil.getBase64(user.getAvatar(), ImagePath.USER_AVATAR_IMAGE));
        }
        userDto.setRole(user.getRole());
        userDto.setStatus(user.getStatus());
        userDto.setCreatedTime(DateUtil.format(user.getCreatedTime()));
        userDto.setUpdatedTime(DateUtil.format(user.getUpdatedTime()));
        return userDto;
    }

    private User validateAndGetUser(Long userId) {
        User user = userDao.getUserById(userId);
        if (user == null) {
            throw new UserException(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }


    private User validateAndGetUser(String identifier) {
        User user = userDao.getUserByIdentifier(identifier);
        if (user == null) {
            throw new UserException(ErrorCode.IDENTIFIER_NOT_FOUND);
        }
        return user;
    }

    private void validateUsernameIsUnique(Long id, String username) {
        User user = userDao.getUserByUsername(username);
        if (user != null && user.getId() != id) {
            throw new UserException(ErrorCode.USERNAME_EXISTS);
        }
    }

    private void validateEmailIsUnique(Long id, String email) {
        User user = userDao.getUserByEmail(email);
        if (user != null && user.getId() != id) {
            throw new UserException(ErrorCode.EMAIL_EXISTS);
        }
    }

    private String handlerAvatar(String base64Avatar) {
        String filename = "";
        if (base64Avatar!=null && !base64Avatar.isEmpty()) {
            filename = ImageUtil.upload(base64Avatar,ImagePath.USER_AVATAR_IMAGE);
        }
        return filename;
    }

    @Override
    public UserDto getUserByIdentifier(LoginInfoDto loginInfoDto) {
        User user = validateAndGetUser(loginInfoDto.getIdentifier());
        if (!PasswordUtil.check(loginInfoDto.getPassword(), user.getPassword())) {
            throw new UserException(ErrorCode.PASSWORD_ERROR);
        }
        return buildUserDto(user);
    }

    @Override
    public UserDto getProfile(String username) {
        User user = validateAndGetUser(username);
        return buildUserDto(user);
    }

    @Override
    @Transactional
    public UserDto updateProfile(UserDto userDto) {
        User user = validateAndGetUser(userDto.getId());
        validateEmailIsUnique(userDto.getId(),userDto.getEmail());
        validateUsernameIsUnique(userDto.getId(),userDto.getUsername());
        String imagePath = handlerAvatar(userDto.getAvatar());
        user.setAvatar(imagePath);
        user.setUsername(userDto.getUsername());
        user.setEmail(userDto.getEmail());
        user.setUpdatedTime(new Date());
        userDao.updateProfile(user);
        return buildUserDto(userDao.getUserById(user.getId()));
    }

    @Override
    public void updatePassword(PasswordDto passwordDto) {
        User user = validateAndGetUser(passwordDto.getUserId());
        if (!PasswordUtil.check(passwordDto.getPassword(), user.getPassword()))
            throw new UserException(ErrorCode.PASSWORD_ERROR);

        String newPasswordEncrypt = PasswordUtil.encrypt(passwordDto.getNewPassword());
        if (PasswordUtil.check(passwordDto.getNewPassword(), user.getPassword())) {
            throw new UserException(ErrorCode.PASSWORD_NOT_ALLOW_SAME);
        }
        user.setPassword(newPasswordEncrypt);
        try {
            userDao.updatePassword(user);
        } catch (Exception e) {
            throw new UserException(ErrorCode.INTERNAL_ERROR);
        }

    }

    @Override
    @Transactional
    public void save(RegistrationInfoDto registrationInfoDto) {
        User user = userDao.getUserByUsername(registrationInfoDto.getUsername());
        if (user != null) {
            throw new UserException(ErrorCode.USER_EXISTS);
        }
        user = userDao.getUserByEmail(registrationInfoDto.getEmail());
        if (user != null) {
            throw new UserException(ErrorCode.EMAIL_EXISTS);
        }
        String imagePath = handlerAvatar(registrationInfoDto.getAvatar());
        user = new User();
        user.setUsername(registrationInfoDto.getUsername());
        user.setEmail(registrationInfoDto.getEmail());
        user.setPassword(PasswordUtil.encrypt(registrationInfoDto.getPassword()));
        user.setRole("ROLE_USER");
        user.setAvatar(imagePath);
        user.setStatus(1);
        userDao.save(user);
    }
}
