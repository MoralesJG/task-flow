package com.task.flow.repository;

import com.task.flow.model.User;

import java.util.List;
import java.util.Optional;

public interface IUserRepository {
    User save (User user);
    List<User> findAll();
    Optional<User> findById(Long id);
    void deleteById(Long id);
}
