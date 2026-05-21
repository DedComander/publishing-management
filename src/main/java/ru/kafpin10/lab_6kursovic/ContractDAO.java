package ru.kafpin10.lab_6kursovic;

import java.util.List;
import java.util.Optional;

public interface ContractDAO {
    Contract create(Contract contract);
    Optional<Contract> findById(Long id);
    Optional<Contract> findByOrderId(Long orderId);
    List<Contract> findAll();
    boolean update(Contract contract);
    boolean delete(Long id);
}