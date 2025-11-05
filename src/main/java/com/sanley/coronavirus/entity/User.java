package com.sanley.coronavirus.entity;

import lombok.Data;

import java.math.BigInteger;
import java.util.List;

@Data
public class User {
    private int id;
    private String username;
    private String name;
    private String password;
    private BigInteger phone;
    private String unit;
    private List<Authentication> authenticationList;
}
