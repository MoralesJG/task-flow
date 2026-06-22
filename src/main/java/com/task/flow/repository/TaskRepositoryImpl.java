package com.task.flow.repository;

import com.task.flow.model.Priority;
import com.task.flow.model.Status;
import com.task.flow.model.Task;
import com.task.flow.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TaskRepositoryImpl implements ITaskRepository{

    private final JdbcTemplate jdbcTemplate;//se encarga de conectar a la DB

    //el siguiente rowmapper convierte filas SQL en codigo Java
    private final RowMapper<Task> rowMapper =(resultSet, numRow) ->{
        Task taskRowMapper = new Task();
        User user = new User();

        //definiendo el STATUS
        Status statusRowMapper = switch (resultSet.getString("status")){
            case "pendiente" -> Status.PENDIENTE;
            case "en progreso" -> Status.EN_PROGRESO;
            case "terminado" -> Status.TERMINADO;
            default -> throw new IllegalArgumentException("Valor de estatus inesperado en la BD: " + resultSet.getString("status"));
        };

        //definiendo el PRIORITY
        Priority priorityRowMapper = switch (resultSet.getString("priority")){
            case "baja" -> Priority.BAJA;
            case "media" -> Priority.MEDIA;
            case "alta" -> Priority.ALTA;
            default -> throw new IllegalArgumentException("Valor de prioridad inesperado en la BD: " + resultSet.getString("priority"));
        };
        taskRowMapper.setId(resultSet.getLong("tasks_id"));
        taskRowMapper.setTitle(resultSet.getString("title"));
        taskRowMapper.setDescription(resultSet.getString("description"));
        taskRowMapper.setStatus(statusRowMapper);
        taskRowMapper.setPriority(priorityRowMapper);
        taskRowMapper.setCreatedAt(resultSet.getObject("created_at",java.time.LocalDateTime.class));
        taskRowMapper.setCompletedAt(resultSet.getObject("completed_at", java.time.LocalDate.class));
        taskRowMapper.setDueAt(resultSet.getObject("due_date",java.time.LocalDate.class));
        //extraemos el USER
        user.setId(resultSet.getLong("users_id"));
        user.setName(resultSet.getString("first_name"));
        user.setLastName(resultSet.getString("last_name"));
        user.setEmail(resultSet.getString("email"));
        //se asigna el user al rowmapper
        taskRowMapper.setUser(user);
        return taskRowMapper;
    };

    @Override
    public Task save(Task task) {
        String priority = switch (task.getPriority()) {
            case BAJA -> "baja";
            case MEDIA -> "media";
            case ALTA -> "alta";
        };

        if(task.getId()==null){
            String sql = "INSERT INTO tasks (title, description, status, priority, created_at, completed_at, due_date, users_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();//recupera el id generado por la DB
            jdbcTemplate.update(Connection ->{
                PreparedStatement ps = Connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
                ps.setString(1, task.getTitle());
                ps.setString(2, task.getDescription());
                ps.setString(3, task.getStatus().getValue());
                ps.setString(4, priority);
                ps.setObject(6, task.getCompletedAt() != null ? task.getCompletedAt() : null);
                ps.setObject(7, task.getDueAt() != null ? task.getDueAt() : null);
                ps.setObject(8, task.getUser().getId());
                return ps;
            },keyHolder);
            if(keyHolder.getKey() != null) task.setId(keyHolder.getKey().longValue());

            return task;//es redundante porque ya está abajo pero para dejar claro que aquí se mandaría con el id
        }else{
            String sql = "UPDATE tasks SET title=?, description=?, status=?, priority=?, created_at=?, " +
                    "completed_at=?, due_date=?, users_id=? WHERE tasks_id=?";
            jdbcTemplate.update(sql,task.getTitle(),task.getDescription(),task.getStatus().getValue(),priority,
                    task.getCreatedAt(),task.getCompletedAt(),task.getDueAt(),task.getUser().getId(),task.getId());
        }
        return task;
    }

    @Override
    public List<Task> findAll() {
        String sql = """
                SELECT t.tasks_id, t.title, t.description, t.status, t.priority, t.created_at, t.completed_at, 
                t.due_date, u.users_id, u.first_name, u.last_name, u.EMAIL FROM tasks t INNER JOIN 
                users u ON t.users_id = u.users_id
                """;
        return jdbcTemplate.query(sql,rowMapper);
    }

    @Override
    public Optional<Task> findById(Long id) {
        String sql = """
                SELECT t.tasks_id, t.title, t.description, t.status, t.priority, t.created_at, t.completed_at, 
                t.due_date, u.users_id, u.first_name, u.last_name, u.EMAIL FROM tasks t INNER JOIN 
                users u ON t.users_id = u.users_id WHERE t.tasks_id = ?
                """;
        try{
            return Optional.ofNullable(jdbcTemplate.queryForObject(sql,rowMapper,id));
        }catch (EmptyResultDataAccessException e){
            return Optional.empty();
        }
    }//findById

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM tasks WHERE tasks_id = ?";
        jdbcTemplate.update(sql,id);
    }//deleteById
}
