package com.task.flow.repository;

import com.task.flow.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements IUserRepository{

    private final JdbcTemplate jdbcTemplate;

    //RowMapper para convertir filas sql a Java
    private final RowMapper<User> rowMapper = (resultSet, numRow) ->{
        User userRowMapper = new User();
        userRowMapper.setId(resultSet.getLong("users_id"));
        userRowMapper.setName(resultSet.getString("first_name"));
        userRowMapper.setLastName(resultSet.getString("last_name"));
        userRowMapper.setEmail(resultSet.getString("email"));
        return userRowMapper;
    };

    @Override
    public User save(User user) {
        if(user.getId()==null){
            String sql = "INSERT INTO users (first_name, last_name, email) VALUES (?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();//recupera el ID generado en la DB
            jdbcTemplate.update(Connection ->{
                PreparedStatement ps = Connection.prepareStatement(sql, new String []{"users_id"});//se especifica la
                //columna que trarerá de vuelta en este caso users_id ya que así validamos
                ps.setString(1, user.getName());
                ps.setString(2, user.getLastName());
                ps.setString(3, user.getEmail());
                return ps;
            }, keyHolder);
            if(keyHolder.getKey() != null) user.setId(keyHolder.getKey().longValue()); //se asigna el id si noesnull
            return user;//es redundante porque ya está abajo pero para dejar claro que aquí se mandaría con el id
        }else {
            String sql = "UPDATE users set first_name=?, last_name=?, email=? WHERE users_id=?";
            jdbcTemplate.update(sql,
                    user.getName(),
                    user.getLastName(),
                    user.getEmail(),
                    user.getId());
        }

        return user;
    }//cierre save

    @Override
    public List<User> findAll() {
        String sql = "SELECT * FROM users";
        return jdbcTemplate.query(sql,rowMapper);
    }//cierre del findAll

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM users WHERE users_id=?";
        try {
            return Optional.ofNullable(jdbcTemplate.queryForObject(sql,rowMapper,id));//se retorna correcto
        }catch (EmptyResultDataAccessException e){
            return Optional.empty();//se retorna vacío
        }
    }//cierre del findById

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM users WHERE users_id=?";
        jdbcTemplate.update(sql,id);
    }//cierre del deleteById
}
