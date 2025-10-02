package com.example.user.repository.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class Document {
    private String name;

    private String url;

    private LocalDate uploadedAt;
}