package br.ucsal.arq.pedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record PedidoRequest(
        @NotNull(message = "é obrigatório") Long clienteId,
        @NotEmpty(message = "deve ter ao menos 1 item") List<@Valid ItemRequest> itens) {

    public record ItemRequest(
            @NotNull(message = "é obrigatório") Long produtoId,
            @NotNull(message = "é obrigatório") @Positive(message = "deve ser maior que zero") Integer quantidade) {}
}
