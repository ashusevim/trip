package com.packbuddy.mapper;

import com.packbuddy.dto.UserDto;
import com.packbuddy.entities.User;

public class UserMapper {

    // Convert User Entity to UserDto
    public static UserDto mapToUserDto(User user) {
        return new UserDto(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                null
        );
    }

    // Convert UserDto to User Entity
    public static User mapToUser(UserDto userDto) {
        User user = new User();
        user.setUserId(userDto.getUserId());
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPhone(userDto.getPhone());
        user.setRole(userDto.getRole());
        // We don't map password here for security; 
        // Password handling usually happens in a "Register" method.
        return user;
    }
}