package com.cocinacapital.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmailDto {
    @NotBlank(message = "El correo es obligatorio")
    @Pattern(
            regexp = "^[A-Za-z0-9.\\-+_%]+@[A-Za-z0-9_.]+\\.(com|cl|es|org)$",
            message = "Ingrese un correo válido"
    )
    private String email;
}
