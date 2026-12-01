package br.ucsal.arq.produtos.dto;

import jakarta.validation.constraints.*;

public record BaixaEstoqueRequest(@NotNull @Positive(message = "deve ser maior que zero") Integer quantidade) {}
