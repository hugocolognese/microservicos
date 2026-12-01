package br.ucsal.arq.pedidos.dto;

import br.ucsal.arq.pedidos.model.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(Long id, Long clienteId, String nomeCliente, LocalDateTime dataCriacao,
                             StatusPedido status, BigDecimal total, List<Item> itens) {

    public record Item(Long produtoId, String nomeProduto, Integer quantidade, BigDecimal precoUnitario, BigDecimal subtotal) {}

    public static PedidoResponse de(Pedido p) {
        List<Item> itens = p.getItens().stream()
                .map(i -> new Item(i.getProdutoId(), i.getNomeProduto(), i.getQuantidade(), i.getPrecoUnitario(), i.getSubtotal()))
                .toList();
        return new PedidoResponse(p.getId(), p.getClienteId(), p.getNomeCliente(), p.getDataCriacao(),
                p.getStatus(), p.getTotal(), itens);
    }
}
