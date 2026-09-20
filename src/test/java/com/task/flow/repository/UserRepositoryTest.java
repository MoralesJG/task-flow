package com.task.flow.repository;

import com.task.flow.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest//habilita el modo test
@Transactional//anotación importante que empieza el @test se hace CRUD si se require y luego elimina todos los
//cambios de la DB para dejarla limpia para el siguiente @test, osea hace ROLLBACK
@ActiveProfiles("test")//usa el application.properties que tenga test, osea application-test.properties
public class UserRepositoryTest {
    @Autowired//En los test es necesario usar esta anotación porque con esta se le pide a Spring que me de una
    //instancia ya creada y gestionada de esta clase para usarla en el test, es por eso que no usamos anotaciones
    private IUserRepository iUserRepository;

    @Test
//cada prueba lleva la anotación de test y cada test lleva su prepación,actuación y validación
    void saveDeberiaGenerarElID() {
        //Preparar
        User user = new User();
        user.setName("Gabriel");
        user.setLastName("Morales");
        user.setEmail("gabriel.morales@gmail.com");
        //Actuar
        User guardado = iUserRepository.save(user);
        //Validar
        assertNotNull(guardado.getId());
        assertEquals("Gabriel", guardado.getName());
        assertEquals("Morales", guardado.getLastName());
        assertEquals("gabriel.morales@gmail.com", guardado.getEmail());
    }

    @Test
    void findById_deberiaEncontrarUsuarioExistente() {
        //preparar
        User user = new User();
        user.setName("Gabriel");
        user.setLastName("Morales");
        user.setEmail("gabriel.morales@gmail.com");
        //actuar
        User guardado = iUserRepository.save(user);
        Optional<User> buscar = iUserRepository.findById(guardado.getId());
        //validar
        assertTrue(buscar.isPresent());

        User encontrado = buscar.get();

        assertEquals(guardado.getId(), encontrado.getId());
        assertEquals("Gabriel", encontrado.getName());
        assertEquals("Morales", encontrado.getLastName());
    }

    @Test
    void findById_deberiaRetornarEmptySiNoExist(){
        //preparar
        //actuar
        Optional<User> buscar = iUserRepository.findById(99999999L);

        //validar
        assertFalse(buscar.isPresent());
    }

    @Test
    void findAll_deberiaEncontrarTodosLosUsuarios(){
        //preparar
        //usuario 1
        User user1 = new User();
        user1.setName("Gabriel");
        user1.setLastName("Morales");
        user1.setEmail("gabriel.morales@gmail.com");
        //usuario 2
        User user2 = new User();
        user2.setName("Shanty");
        user2.setLastName("Perez");
        user2.setEmail("pjuly63@gmail.com");

        //actuar
        iUserRepository.save(user1);
        iUserRepository.save(user2);
        List<User> listado = iUserRepository.findAll();

        //validar
        assertFalse(listado.isEmpty());
        assertEquals(2,listado.size());
        assertTrue(
                listado.stream()
                        .anyMatch(user -> user.getEmail().equals("gabriel.morales@gmail.com"))
        );

        assertTrue(
                listado.stream()
                        .anyMatch(user -> user.getEmail().equals("pjuly63@gmail.com"))
        );
    }

    @Test
    void findAll_NoDeberiaEncontrarUsuarios(){
        //preparar
        //actuar
        List<User> listado = iUserRepository.findAll();

        //validar
        assertTrue(listado.isEmpty());
    }

    @Test
    void delete_deberiaEliminar(){
        //preparar
        User usuario = new User();
        usuario.setName("Gabriel");
        usuario.setLastName("Morales");
        usuario.setEmail("celsosaid4@gmail.com");

        //actuar
        User guardado = iUserRepository.save(usuario);
        iUserRepository.deleteById(guardado.getId());

        Optional<User> validando  = iUserRepository.findById(guardado.getId());

        //validar
        assertTrue(validando.isEmpty());
    }

    @Test
    void delete_deberiaEliminarSoloUnUsuario(){
        //preparar
        User user1 = new User();
        user1.setName("Gabriel");
        user1.setLastName("Morales");
        user1.setEmail("celsosaid4@gmail.com");

        User user2 = new User();
        user2.setName("Montse <3");
        user2.setLastName("Perez");
        user2.setEmail("mipreciosamontse@gmail.com");

        //actuar
        User gabriel = iUserRepository.save(user1);
        User montse = iUserRepository.save(user2);
        Optional<User> userEncontrado = iUserRepository.findById(gabriel.getId());
        List<User> listado = iUserRepository.findAll();//para saber el tamaño de la lista antes de borrar 1 user
        iUserRepository.deleteById(userEncontrado.get().getId());
        List<User> listadoMenos1 = iUserRepository.findAll();//tamañoluego de eliminar 1 user

        //validar
        assertEquals(listado.size()-listadoMenos1.size(),1);
        assertTrue(iUserRepository.findById(gabriel.getId()).isEmpty());
        assertTrue(iUserRepository.findById(montse.getId()).isPresent());

    }
}
