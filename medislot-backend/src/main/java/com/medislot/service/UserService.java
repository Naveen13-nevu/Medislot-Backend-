package com.medislot.service;

import com.medislot.dto.request.UpdateProfileRequest;
import com.medislot.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse getById(String id);
    UserResponse updateProfile(String userId, UpdateProfileRequest request);
    List<UserResponse> getAllPatients();
    List<UserResponse> getAllUsers();
}
