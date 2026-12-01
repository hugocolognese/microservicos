package br.ucsal.arq.clientes.dto;

import jakarta.validation.constraints.*;

public record ClienteRequest(
        @NotBlank(message = "é obrigatório") String nome,
        @NotBlank(message = "é obrigatório") @Email(message = "deve ser um e-mail válido") String email,
        String telefone) {}
