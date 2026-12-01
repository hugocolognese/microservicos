package br.ucsal.arq.pedidos.client;

import java.math.BigDecimal;

/** Cópia do contrato público do produtos-service. */
public record ProdutoDTO(Long id, String nome, BigDecimal preco, Integer estoque) {}
