package com.cocinacapital.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class UsuarioLogin {

    @NotBlank(message = "El correo es obligatorio")
    @Pattern(
        regexp = "^[A-Za-z0-9,_.+%]+@[A-Za-z0-9.-]+\\.(com|cl|es|org)$",
        message = "Ingrese un correo electrónico válido. Ej: .com, .cl, .es, .org"
    )
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 4, message = "La contraseña debe tener al menos 4 caracteres")
    private String password;
}
