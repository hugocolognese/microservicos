package br.ucsal.arq.clientes.service;

import br.ucsal.arq.clientes.dto.*;
import br.ucsal.arq.clientes.exception.*;
import br.ucsal.arq.clientes.model.Cliente;
import br.ucsal.arq.clientes.repository.ClienteRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteServiceImpl implements ClienteService {
    private final ClienteRepository repo;

    public ClienteServiceImpl(ClienteRepository repo) { this.repo = repo; }

    public List<ClienteResponse> listar() { return repo.findAll().stream().map(ClienteResponse::de).toList(); }

    public ClienteResponse buscar(Long id) { return ClienteResponse.de(obter(id)); }

    @Transactional
    public ClienteResponse criar(ClienteRequest r) {
        if (repo.existsByEmail(r.email())) throw new ConflitoException("Já existe cliente com o e-mail " + r.email());
        return ClienteResponse.de(repo.save(new Cliente(r.nome(), r.email(), r.telefone())));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest r) {
        Cliente c = obter(id);
        if (repo.existsByEmailAndIdNot(r.email(), id)) throw new ConflitoException("E-mail já usado por outro cliente");
        c.atualizar(r.nome(), r.email(), r.telefone());
        return ClienteResponse.de(repo.save(c));
    }

    @Transactional
    public void excluir(Long id) { repo.delete(obter(id)); }

    private Cliente obter(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cliente " + id + " não encontrado"));
    }
}
