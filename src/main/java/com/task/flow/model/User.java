package com.task.flow.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long id;
    @NotBlank(message = "El nombre no puede ir vacío")
    private String name;
    @NotBlank(message = "El apellido no puede ir vacío")
    private String lastName;
    @NotBlank(message = "El correo no debe estar vacío")
    @Email(message = "Correo no válido")
    private String email;

}
