package br.ucsal.arq.produtos.service;

import br.ucsal.arq.produtos.dto.*;
import br.ucsal.arq.produtos.exception.RecursoNaoEncontradoException;
import br.ucsal.arq.produtos.model.Produto;
import br.ucsal.arq.produtos.repository.ProdutoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProdutoServiceImpl implements ProdutoService {
    private final ProdutoRepository repo;

    public ProdutoServiceImpl(ProdutoRepository repo) { this.repo = repo; }

    public List<ProdutoResponse> listar() { return repo.findAll().stream().map(ProdutoResponse::de).toList(); }

    public ProdutoResponse buscar(Long id) { return ProdutoResponse.de(obter(id)); }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest r) {
        return ProdutoResponse.de(repo.save(new Produto(r.nome(), r.preco(), r.estoque())));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest r) {
        Produto p = obter(id);
        p.atualizar(r.nome(), r.preco(), r.estoque());
        return ProdutoResponse.de(repo.save(p));
    }

    @Transactional
    public void excluir(Long id) { repo.delete(obter(id)); }

    @Transactional
    public ProdutoResponse baixarEstoque(Long id, int quantidade) {
        Produto p = obter(id);
        p.baixarEstoque(quantidade);
        return ProdutoResponse.de(repo.save(p));
    }

    private Produto obter(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Produto " + id + " não encontrado"));
    }
}
