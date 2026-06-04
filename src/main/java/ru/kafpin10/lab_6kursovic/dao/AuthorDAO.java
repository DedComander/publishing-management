package ru.kafpin10.lab_6kursovic.dao;

import ru.kafpin10.lab_6kursovic.model.Author;

import java.util.List;
import java.util.Optional;


public interface AuthorDAO {

    Author create(Author author);
    Optional<Author> findById(Long id);
    List<Author> findAll();

    boolean update(Author author);
    boolean delete(Long id);


    Optional<Author> findByEmail(String email);
}