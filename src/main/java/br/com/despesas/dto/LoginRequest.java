package br.com.despesas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@Email @NotBlank(message = "não pode estar em branco")
                           String email,
                           @NotBlank(message = "não pode estar em branco")
                           String senha) {

}