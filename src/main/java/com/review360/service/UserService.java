package com.review360.service;

import com.review360.dto.UserResponse;
import com.review360.entity.UserRole;

import java.util.List;

public interface UserService {
    List<UserResponse> getAllUsers();
    List<UserResponse> getUsersByRole(UserRole role);
    UserResponse getUserById(String id);
}
