package br.ucsal.arq.produtos.dto;

import br.ucsal.arq.produtos.model.Produto;
import java.math.BigDecimal;

public record ProdutoResponse(Long id, String nome, BigDecimal preco, Integer estoque) {
    public static ProdutoResponse de(Produto p) {
        return new ProdutoResponse(p.getId(), p.getNome(), p.getPreco(), p.getEstoque());
    }
}
