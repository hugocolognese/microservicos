package br.ucsal.arq.produtos.model;

import br.ucsal.arq.produtos.exception.ConflitoException;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produtos")
public class Produto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nome;
    @Column(nullable = false)
    private BigDecimal preco;
    @Column(nullable = false)
    private Integer estoque;

    protected Produto() {}

    public Produto(String nome, BigDecimal preco, Integer estoque) {
        this.nome = nome; this.preco = preco; this.estoque = estoque;
    }

    public void atualizar(String nome, BigDecimal preco, Integer estoque) {
        this.nome = nome; this.preco = preco; this.estoque = estoque;
    }

    /** Regra de negócio encapsulada na entidade. */
    public void baixarEstoque(int quantidade) {
        if (quantidade > estoque)
            throw new ConflitoException("Estoque insuficiente para '" + nome + "' (disponível: " + estoque + ")");
        estoque -= quantidade;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public BigDecimal getPreco() { return preco; }
    public Integer getEstoque() { return estoque; }
}
