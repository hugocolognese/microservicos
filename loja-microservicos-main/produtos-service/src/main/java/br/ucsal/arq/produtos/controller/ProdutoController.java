package br.ucsal.arq.produtos.controller;

import br.ucsal.arq.produtos.dto.*;
import br.ucsal.arq.produtos.service.ProdutoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {
    private final ProdutoService service;

    public ProdutoController(ProdutoService service) { this.service = service; }

    @GetMapping
    public List<ProdutoResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ProdutoResponse buscar(@PathVariable Long id) { return service.buscar(id); }

    @PostMapping
    public ResponseEntity<ProdutoResponse> criar(@Valid @RequestBody ProdutoRequest req) {
        ProdutoResponse p = service.criar(req);
        return ResponseEntity.created(URI.create("/produtos/" + p.id())).body(p);
    }

    @PutMapping("/{id}")
    public ProdutoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    /** Usado pelo pedidos-service para baixar o estoque ao registrar um pedido. */
    @PostMapping("/{id}/baixa-estoque")
    public ProdutoResponse baixarEstoque(@PathVariable Long id, @Valid @RequestBody BaixaEstoqueRequest req) {
        return service.baixarEstoque(id, req.quantidade());
    }
}
