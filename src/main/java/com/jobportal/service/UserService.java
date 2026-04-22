package com.jobportal.service;

import com.jobportal.domain.User;
import com.jobportal.dto.UserRegistrationDto;

import java.util.Optional;

public interface UserService {
    User saveUser(UserRegistrationDto registrationDto);
    Optional<User> findByEmail(String email);
    User findById(Long id);
    void updateUser(User user);
    long getCount();
    void deleteUser(Long id);
}
