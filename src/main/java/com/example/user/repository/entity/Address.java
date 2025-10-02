package com.example.user.repository.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Address {

    private AddressType addressType;

    private String addressLine1;

    private String addressLine2;

    private String country;

    private String state;

    private String city;

    private Integer pincode;

}