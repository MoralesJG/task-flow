package com.task.flow.repository;

import com.task.flow.model.Priority;
import com.task.flow.model.Status;
import com.task.flow.model.Task;
import com.task.flow.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class TaskRepositoryTest {

    @Autowired
    ITaskRepository iTaskRepository;
    @Autowired
    IUserRepository iUserRepository;

    @Test
    void saveDeberiaGenerarElIDyMapearSusDatos(){
        //preparar
        Task task = creacionDeUserYTask();

        //Actuar
        Task taskSave = iTaskRepository.save(task);
        Optional<Task> taskGuardado = iTaskRepository.findById(taskSave.getId());

        //validar
        assertTrue(taskGuardado.isPresent());
        assertNotNull(taskGuardado.get().getId());
        assertEquals("Tarea Proactiva",taskGuardado.get().getTitle());
        assertEquals("pendiente",taskGuardado.get().getStatus().getValue());
        assertEquals(Priority.BAJA,taskGuardado.get().getPriority());
        assertNotNull(taskGuardado.get().getCreatedAt());
        assertEquals("2026-10-25", taskGuardado.get().getDueAt().toString());
        //validando el JOIN
        assertEquals("Gabriel",taskGuardado.get().getUser().getName());
        assertEquals("Morales",taskGuardado.get().getUser().getLastName());
        assertEquals("celsosaid4@gmail.com",taskGuardado.get().getUser().getEmail());
    }

    @Test
    void findById_deberiaEncontrarTareaExistente(){
        //preparar
        Task task = creacionDeUserYTask();

        //actuar
        Task guardado = iTaskRepository.save(task);
        Optional<Task> encontrado = iTaskRepository.findById(guardado.getId());

        //validar
        assertTrue(encontrado.isPresent());
        assertEquals("Tarea Proactiva",encontrado.get().getTitle());
        assertEquals(guardado.getId(),encontrado.get().getId());
    }

    @Test
    void findById_NodeberiaEncontrarTarea(){
        //preparar
        //actuar
        Optional<Task> noEncontrado = iTaskRepository.findById(999999999L);

        //validar
        assertTrue(noEncontrado.isEmpty());
    }

    @Test
    void findAll_deberiaEncontrarTodosLasTareas(){
        //preparar
        User user = new User();
        user.setName("Gabriel");
        user.setLastName("Morales");
        user.setEmail("celsosaid4@gmail.com");
        User guardado = iUserRepository.save(user);

        Task task1 = new Task();
        task1.setTitle("Tarea Proactiva");
        task1.setDescription("signar al sumiso del gerente de operaciones");
        task1.setStatus(Status.PENDIENTE);
        task1.setPriority(Priority.BAJA);
        task1.setDueAt(LocalDate.parse("2026-10-25"));
        task1.setUser(guardado);

        Task task2 = new Task();
        task2.setTitle("Encontrar nuevo trabajo");
        task2.setDescription("buscar en plataformas como Indeed o OCC");
        task2.setStatus(Status.PENDIENTE);
        task2.setPriority(Priority.ALTA);
        task2.setDueAt(LocalDate.parse("2026-10-30"));
        task2.setUser(guardado);

        //actuar
        Task guardado1 = iTaskRepository.save(task1);
        Task guardado2 = iTaskRepository.save(task2);
        List<Task> tarea = iTaskRepository.findAll();

        //validar
        assertFalse(tarea.isEmpty());
        assertEquals(2, tarea.size());
        assertTrue(tarea.stream().anyMatch(task -> task.getTitle().equals("Tarea Proactiva")));
        assertTrue(tarea.stream().anyMatch(task -> task.getTitle().equals("Encontrar nuevo trabajo")));
    }

    @Test
    void findAll_NoDeberiaEncontrarTareas(){
        //preparar
        //actuar
        List<Task> tareas = iTaskRepository.findAll();

        //validar
        assertTrue(tareas.isEmpty());
    }

    @Test
    void delete_deberiaEliminar(){
        //preparar
        Task task = creacionDeUserYTask();

        //actuar
        Task guardado = iTaskRepository.save(task);
        iTaskRepository.deleteById(guardado.getId());
        Optional<Task> taskEcontrado = iTaskRepository.findById(guardado.getId());

        //validar
        assertTrue(taskEcontrado.isEmpty());


    }

    @Test
    void delete_deberiaEliminarSolo1Task(){
        //preparar
        User user = new User();
        user.setName("Gabriel");
        user.setLastName("Morales");
        user.setEmail("celsosaid4@gmail.com");
        User guardado = iUserRepository.save(user);

        Task task1 = new Task();
        task1.setTitle("Tarea Proactiva");
        task1.setDescription("signar al sumiso del gerente de operaciones");
        task1.setStatus(Status.PENDIENTE);
        task1.setPriority(Priority.BAJA);
        task1.setDueAt(LocalDate.parse("2026-10-25"));
        task1.setUser(guardado);

        Task task2 = new Task();
        task2.setTitle("Encontrar nuevo trabajo");
        task2.setDescription("buscar en plataformas como Indeed o OCC");
        task2.setStatus(Status.PENDIENTE);
        task2.setPriority(Priority.ALTA);
        task2.setDueAt(LocalDate.parse("2026-10-30"));
        task2.setUser(guardado);

        //actuar
        Task guardado1 = iTaskRepository.save(task1);
        Task guardado2 = iTaskRepository.save(task2);
        iTaskRepository.deleteById(task2.getId());

        //validar
        assertTrue(iTaskRepository.findById(guardado1.getId()).isPresent());
        assertTrue(iTaskRepository.findById(guardado2.getId()).isEmpty());
    }



    Task creacionDeUserYTask(){
        //preparar
        User user = new User();
        user.setName("Gabriel");
        user.setLastName("Morales");
        user.setEmail("celsosaid4@gmail.com");
        User guardado = iUserRepository.save(user);

        Task task = new Task();
        task.setTitle("Tarea Proactiva");
        task.setDescription("signar al sumiso del gerente de operaciones");
        task.setStatus(Status.PENDIENTE);
        task.setPriority(Priority.BAJA);
        task.setDueAt(LocalDate.parse("2026-10-25"));
        task.setUser(guardado);
        return task;
    }
}
