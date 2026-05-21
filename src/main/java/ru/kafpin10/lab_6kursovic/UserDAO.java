package ru.kafpin10.lab_6kursovic;

import java.util.Optional;

public interface UserDAO {
    Optional<User> findByPhone(String phone);
    boolean authenticate(String phone, String password);
    Optional<User> findById(Long id);
}