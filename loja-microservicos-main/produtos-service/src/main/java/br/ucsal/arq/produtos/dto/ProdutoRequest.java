package br.ucsal.arq.produtos.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProdutoRequest(
        @NotBlank(message = "é obrigatório") String nome,
        @NotNull(message = "é obrigatório") @Positive(message = "deve ser maior que zero") BigDecimal preco,
        @NotNull(message = "é obrigatório") @PositiveOrZero(message = "não pode ser negativo") Integer estoque) {}
