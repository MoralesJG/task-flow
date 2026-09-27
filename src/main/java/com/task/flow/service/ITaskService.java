package com.task.flow.service;

import com.task.flow.model.Task;

import java.util.List;
import java.util.Optional;

public interface ITaskService {
    Task save (Task task);
    List<Task> findAll();
    Optional<Task> findById(Long id);
    void deleteById(Long id);
}
