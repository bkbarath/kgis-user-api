package com.example.user.service.impl;

import com.example.user.exception.DataNotFoundException;
import com.example.user.repository.UserRepository;
import com.example.user.repository.entity.User;
import com.example.user.service.UserService;
//import com.example.user.service.mapper.UserServiceMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

/**
 * API call @service implementation class implements with User service abstract class
 */
@Service
public class UserServiceImpl implements UserService {

    // declare final repository
    private final UserRepository userRepository;

    // initialize final repository
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /*
     * Function to create user
     * */
    @Override
    public User createUser(User user) {
        // Get all users sorted by userId
        List<User> userList = userRepository.findAll();

        String nextUserId = "User01";

        if (!userList.isEmpty()) {
            Optional<String> maxUserId = userList.stream()
                    .map(User::getUserId)
                    .max(Comparator.comparingInt(u -> Integer.parseInt(u.replace("USER", ""))));

            int lastNumber = Integer.parseInt(maxUserId.get().replace("USER", ""));
            int newNumber = lastNumber + 1;
            nextUserId = String.format("USER%02d", newNumber); // keeps two digits
        }

        // Assign the generated userId
        user.setUserId(nextUserId);

        return userRepository.save(user);
    }

    /*
     * api method to get user by uuid
     * */
    @Override
    public User getUserByUuid(String id) {
        Optional<User> user = userRepository.findById(id);

        if (user.isEmpty()) {
            throw new DataNotFoundException("User Not Found For Given ID");
        }
        return user.get();
    }

    /*
     * Function to update user by uuid
     * */
    @Override
    public User updateUser(String id, User user) {
        User userFromDB = userRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("User Not Found For Given ID"));

        // ID should remain the same
        user.setId(userFromDB.getId());

        // update modifiedAt
        user.setModifiedAt(LocalDate.now());

        return userRepository.save(user);
    }


    /*
     * Function to get list of all user*/
    @Override
    public List<User> getAllUser() {
        List<User> userList = userRepository.findAll();
        if (userList.isEmpty()) {
            throw new DataNotFoundException("No User Found");
        }
        return userList;
    }

    /*
    Function to delete user by uuid
     * */
    @Override
    public void deleteUser(String id) {
        Optional<User> user = userRepository.findById(id);
        System.out.println(user);
        if (user.isEmpty()) {
            throw new DataNotFoundException("User Not Found For Given ID");
        }

        userRepository.deleteById(user.get().getId());
    }
}
