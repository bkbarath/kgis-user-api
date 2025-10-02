package com.example.user.repository;

import com.example.user.repository.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/*
* @repository for user entity
* */
@Repository
public interface UserRepository extends MongoRepository<User, String> {

//    User findByUuid(String uuid);

}
