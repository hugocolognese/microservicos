package br.ucsal.arq.pedidos.dto;

import br.ucsal.arq.pedidos.model.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull(message = "é obrigatório") StatusPedido status) {}
