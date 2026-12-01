package br.ucsal.arq.clientes.service;

import br.ucsal.arq.clientes.dto.*;
import java.util.List;

public interface ClienteService {
    List<ClienteResponse> listar();
    ClienteResponse buscar(Long id);
    ClienteResponse criar(ClienteRequest req);
    ClienteResponse atualizar(Long id, ClienteRequest req);
    void excluir(Long id);
}
