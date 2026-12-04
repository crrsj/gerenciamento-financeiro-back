package br.com.despesas.dto;

import br.com.despesas.enums.FormaPagamento;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DespesaDto(
        Long id,
        String descricao,
        @NotNull(message = "não pode ser nulo")
        BigDecimal valorTotal,
        @NotNull(message = "não pode ser nulo")
        LocalDate data,
        @NotNull(message = "não pode ser nulo")
        String formaPagamento,
        @NotNull(message = "não pode ser nulo")
        int parcelas,
        @NotBlank(message = "não pode estar em branco")
        String categoria


) {
}
