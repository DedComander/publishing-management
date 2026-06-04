package ru.kafpin10.lab_6kursovic.dao;

import ru.kafpin10.lab_6kursovic.model.User;

import java.util.Optional;

public interface UserDAO {
    Optional<User> findByPhone(String phone);
    boolean authenticate(String phone, String password);
    Optional<User> findById(Long id);
    Optional<User> findByDbLogin(String dbLogin);
}