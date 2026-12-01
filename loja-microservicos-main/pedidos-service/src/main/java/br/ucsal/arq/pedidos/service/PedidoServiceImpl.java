package br.ucsal.arq.pedidos.service;

import br.ucsal.arq.pedidos.client.*;
import br.ucsal.arq.pedidos.dto.*;
import br.ucsal.arq.pedidos.exception.*;
import br.ucsal.arq.pedidos.model.*;
import br.ucsal.arq.pedidos.repository.PedidoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoServiceImpl implements PedidoService {
    private final PedidoRepository repo;
    private final ClienteClient clientes;
    private final ProdutoClient produtos;

    public PedidoServiceImpl(PedidoRepository repo, ClienteClient clientes, ProdutoClient produtos) {
        this.repo = repo; this.clientes = clientes; this.produtos = produtos;
    }

    public List<PedidoResponse> listar(Long clienteId) {
        List<Pedido> lista = clienteId == null ? repo.findAll() : repo.findByClienteId(clienteId);
        return lista.stream().map(PedidoResponse::de).toList();
    }

    public PedidoResponse buscar(Long id) { return PedidoResponse.de(obter(id)); }

    /**
     * Fluxo integrado: 1) valida cliente no clientes-service; 2) valida cada produto e o estoque
     * no produtos-service; 3) baixa o estoque; 4) salva o pedido.
     */
    @Transactional
    public PedidoResponse criar(PedidoRequest req) {
        ClienteDTO cliente = clientes.buscar(req.clienteId());
        Pedido pedido = new Pedido(cliente.id(), cliente.nome());

        for (PedidoRequest.ItemRequest item : req.itens()) {
            ProdutoDTO p = produtos.buscar(item.produtoId());
            if (p.estoque() < item.quantidade())
                throw new ConflitoException("Estoque insuficiente para '" + p.nome() + "' (disponível: " + p.estoque() + ")");
            pedido.adicionarItem(new ItemPedido(p.id(), p.nome(), item.quantidade(), p.preco()));
        }
        for (PedidoRequest.ItemRequest item : req.itens()) {
            produtos.baixarEstoque(item.produtoId(), item.quantidade());
        }
        return PedidoResponse.de(repo.save(pedido));
    }

    @Transactional
    public PedidoResponse atualizarStatus(Long id, StatusRequest req) {
        Pedido p = obter(id);
        p.alterarStatus(req.status());
        return PedidoResponse.de(repo.save(p));
    }

    @Transactional
    public void excluir(Long id) { repo.delete(obter(id)); }

    private Pedido obter(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Pedido " + id + " não encontrado"));
    }
}
