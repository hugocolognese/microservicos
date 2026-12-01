package br.ucsal.arq.pedidos.service;

import br.ucsal.arq.pedidos.dto.*;
import java.util.List;

public interface PedidoService {
    List<PedidoResponse> listar(Long clienteId);
    PedidoResponse buscar(Long id);
    PedidoResponse criar(PedidoRequest req);
    PedidoResponse atualizarStatus(Long id, StatusRequest req);
    void excluir(Long id);
}
