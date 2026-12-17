package com.comid.comid.users.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserProfileUpdateRequest(

        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String firstName,

        @Size(max = 100, message = "El apellido no puede superar los 100 caracteres")
        String lastName,

        @Pattern(
                regexp = "^$|^[+0-9()\\- ]{7,30}$",
                message = "El teléfono no tiene un formato válido"
        )
        String phone,

        @Size(max = 5, message = "El idioma no puede superar los 5 caracteres")
        String language,


        @Size(max = 2048)
        String profileImageUrl

) {
}