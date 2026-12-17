package com.comid.comid.users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public record UserProfileCreationRequest (
    
    @NotBlank 
    @Size (max = 100)
    String firstName,

    @NotBlank
    @Size(max = 100)
    String lastName,

    @Pattern(regexp = "^$|^[+0-9()\\- ]{7,30}$")
    String phone,

    @NotBlank
    @Size(max = 5)
    String language,

    @Size(max = 2048)
    String profileImageUrl

) {}
