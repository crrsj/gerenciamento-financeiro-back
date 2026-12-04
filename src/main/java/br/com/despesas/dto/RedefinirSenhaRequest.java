package br.com.despesas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RedefinirSenhaRequest(@Email @NotBlank(message = "não pode estar em branco")
                                    String email,
                                    @NotBlank(message = "não pode estar em branco")
                                    String chaveRecuperacao,
                                    @NotBlank(message = "não pode estar em branco")
                                    String novaSenha) {

}