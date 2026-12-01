package br.ucsal.arq.pedidos.client;

/** Cópia do contrato público do clientes-service (não é a classe interna dele). */
public record ClienteDTO(Long id, String nome, String email) {}
