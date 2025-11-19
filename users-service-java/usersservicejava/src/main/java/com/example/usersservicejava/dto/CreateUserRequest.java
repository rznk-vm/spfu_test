package com.example.usersservicejava.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateUserRequest {

    @NotBlank(message = "Поле 'Ім'я користувача' є обов'язковим")
    private String username;

    @NotBlank(message = "Поле 'Телефон' є обов'язковим")
    @Pattern(
        regexp = "^\\+380\\d{9}$",
        message = "Телефон має бути у форматі +380XXXXXXXXX"
    )
    private String phone;

    private AddressDto address;

    @NotBlank(message = "Поле 'Роль' є обов'язковим")
    private String role;
}
