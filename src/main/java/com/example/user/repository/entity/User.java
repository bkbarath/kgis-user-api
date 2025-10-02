package com.example.user.repository.entity;

import lombok.*;
import lombok.experimental.Accessors;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.util.List;

@NoArgsConstructor
@Data
@Document("user")
public class User {

    @Id
    private String id;

    private String userId;

    private String username;

    private LocalDate dob;

    private Integer age;

    private Gender gender;

    private List<String> languages;

    private List<com.example.user.repository.entity.Document> document;

    private com.example.user.repository.entity.Document photo;

    private List<Address> addresses;

    private LocalDate createdAt;

    private LocalDate modifiedAt;
}