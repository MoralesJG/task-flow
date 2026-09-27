package com.task.flow.service;

import com.task.flow.exception.ReglaNegocioExeption;
import com.task.flow.exception.ValidationException;
import com.task.flow.model.Status;
import com.task.flow.model.Task;
import com.task.flow.repository.ITaskRepository;
import com.task.flow.repository.IUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements ITaskService{
    private final ITaskRepository iTaskRepository;
    private final Validator validator;
    private final IUserRepository iUserRepository;

    @Override
    @Transactional
    public Task save(Task task)  {
        BindingResult result = new BeanPropertyBindingResult(task, "task");
        validator.validate(task,result);
        if(result.hasErrors()){
            throw new ValidationException(result);
        }

        if ((task.getStatus() == Status.TERMINADO && task.getCompletedAt() == null)
                || (task.getStatus() != Status.TERMINADO && task.getCompletedAt() != null)) {
            throw new ReglaNegocioExeption(
                    "Una tarea terminada debe tener estatus TERMINADO y fecha de finalización"
            );
        }
        if(iUserRepository.findById(task.getUser().getId()).isEmpty()){
            throw new ReglaNegocioExeption("El usuario no existe. Favor de revisar");
        }

        LocalDate fechaCreacion = task.getCreatedAt()==null ? LocalDate.now() : task.getCreatedAt().toLocalDate();
        if(task.getCompletedAt()!=null && task.getCompletedAt().isBefore(fechaCreacion)){
            throw new ReglaNegocioExeption("La fecha de Completado tiene que ser mayor a la fecha de Creación");
        }
        if(task.getDueAt()!=null && task.getDueAt().isBefore(fechaCreacion)){
            throw new ReglaNegocioExeption("La fecha de Vencimiento tiene que ser mayor a la fecha de Creación");
        }
        if (task.getStatus()==null) task.setStatus(Status.PENDIENTE);

        return iTaskRepository.save(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> findAll() {
        return iTaskRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Task> findById(Long id) {
        return iTaskRepository.findById(id);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        iTaskRepository.deleteById(id);
    }
}
