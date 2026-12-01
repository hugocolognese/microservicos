package br.ucsal.arq.pedidos.model;

import br.ucsal.arq.pedidos.exception.ConflitoException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long clienteId;
    private String nomeCliente;
    private LocalDateTime dataCriacao;
    @Enumerated(EnumType.STRING)
    private StatusPedido status;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "pedido_id")
    private List<ItemPedido> itens = new ArrayList<>();

    protected Pedido() {}

    public Pedido(Long clienteId, String nomeCliente) {
        this.clienteId = clienteId; this.nomeCliente = nomeCliente;
        this.dataCriacao = LocalDateTime.now(); this.status = StatusPedido.CRIADO;
    }

    public void adicionarItem(ItemPedido item) { itens.add(item); }

    public BigDecimal getTotal() {
        return itens.stream().map(ItemPedido::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void alterarStatus(StatusPedido novo) {
        if (status == StatusPedido.CANCELADO)
            throw new ConflitoException("Pedido cancelado não pode mudar de status");
        this.status = novo;
    }

    public Long getId() { return id; }
    public Long getClienteId() { return clienteId; }
    public String getNomeCliente() { return nomeCliente; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public StatusPedido getStatus() { return status; }
    public List<ItemPedido> getItens() { return itens; }
}
