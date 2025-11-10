package com.innowise.demo.authservice.dto;

import com.innowise.demo.authservice.model.User;

import java.util.Set;

public record RegisterRequest(String login, String password, Set<User.Role> roles) {}