package br.ucsal.arq.pedidos.client;

import br.ucsal.arq.pedidos.exception.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/** Comunicação HTTP real com o clientes-service (porta 8081). */
@Component
public class ClienteClient {
    private final RestClient http;

    public ClienteClient(@Value("${servicos.clientes.url}") String baseUrl) {
        this.http = RestClient.create(baseUrl);
    }

    public ClienteDTO buscar(Long id) {
        try {
            return http.get().uri("/clientes/{id}", id).retrieve().body(ClienteDTO.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 404)
                throw new RecursoNaoEncontradoException("Cliente " + id + " não existe");
            throw new ServicoIndisponivelException("Erro ao consultar o serviço de clientes");
        } catch (ResourceAccessException e) {
            throw new ServicoIndisponivelException("Serviço de clientes indisponível no momento");
        }
    }
}
