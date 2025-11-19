package com.example.usersservicejava.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddressDto {
    @NotBlank(message = "Поле 'Адреса проживання' є обов'язковим")
    private String living;

    @NotBlank(message = "Поле 'Адреса реєстрації' є обов'язковим")
    private String registration;
}
