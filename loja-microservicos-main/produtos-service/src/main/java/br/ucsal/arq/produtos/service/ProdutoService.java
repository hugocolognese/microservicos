package br.ucsal.arq.produtos.service;

import br.ucsal.arq.produtos.dto.*;
import java.util.List;

public interface ProdutoService {
    List<ProdutoResponse> listar();
    ProdutoResponse buscar(Long id);
    ProdutoResponse criar(ProdutoRequest req);
    ProdutoResponse atualizar(Long id, ProdutoRequest req);
    void excluir(Long id);
    ProdutoResponse baixarEstoque(Long id, int quantidade);
}
