package com.comid.comid.users.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRegistrationRequest(

    @NotBlank (message = "El correo electronico es obligatorio")
    @Email (message = "El correo electronico no es valido")
    @Size (max = 100, message = "El correo electronico no puede tener mas de 100 caracteres")
    String email,

    @NotBlank (message = "La contraseña es obligatoria")
    @Size (min = 8, max = 100, message = "la contraseña debe minimo 8 caracteres")
    String password,

    @NotBlank (message ="El nombre es obligatorio")
    @Size (max = 100, message = "El nombre no puede tener mas de 100 caracteres")
    String firstName,

    @NotBlank (message = "El apellido es obligatorio")
    @Size (max = 100, message = "El apellido no puede tener mas de 100 caracteres")
    String lastName,

    @Pattern(
                regexp = "^$|^[+0-9()\\- ]{7,30}$",
                message = "El teléfono no tiene un formato válido"
        )
        String phone,

    @NotBlank (message = "El idioma es obligatorio")
    @Size (max = 50, message = "El idioma no puede tener mas de 50 caracteres")
    String language
) {

}
