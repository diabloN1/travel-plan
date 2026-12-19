package com.letstravel.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(

        @NotBlank @Size(min = 3, max = 25) String firstName,

        @NotBlank @Size(min = 3, max = 25) String lastName

) {
}