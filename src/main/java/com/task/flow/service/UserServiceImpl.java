package com.task.flow.service;

import com.task.flow.exception.ValidationException;
import com.task.flow.model.User;
import com.task.flow.repository.IUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService{
    private final IUserRepository iUserRepository;
    private final Validator validator;

    @Override
    @Transactional //en caso de error hace rollback para que la DB no se vea afectada
    public User save(User user) {
        BindingResult result = new BeanPropertyBindingResult(user, "user");
        validator.validate(user,result);//se valida el User junto al contenedor de errors "result"

        if(result.hasErrors()){//se procesa si existieron errores
            throw new ValidationException(result);
        }
        return iUserRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return iUserRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return iUserRepository.findById(id);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        iUserRepository.deleteById(id);
    }
}
