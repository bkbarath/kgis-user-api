package com.example.user.service;

import com.example.user.repository.entity.User;

import java.util.List;

/*
* Abstract class for user service
* */
public interface UserService {
    User getUserByUuid(String uuid);

    User createUser(User user);

    User updateUser(String uuid, User user);

    List<User> getAllUser();

    void deleteUser(String uuid);
}
