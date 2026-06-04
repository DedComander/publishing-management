package ru.kafpin10.lab_6kursovic.dao;

import ru.kafpin10.lab_6kursovic.model.Client;

import java.util.List;
import java.util.Optional;

public interface ClientDAO {
    Client create(Client client);
    Optional<Client> findById(Long id);
    List<Client> findAll();
    boolean update(Client client);
    boolean delete(Long id);
    Optional<Client> findByEmail(String email);
    Optional<Client> findByInn(String inn);
}