package br.ucsal.arq.pedidos.client;

import br.ucsal.arq.pedidos.exception.*;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/** Comunicação HTTP real com o produtos-service (porta 8082). */
@Component
public class ProdutoClient {
    private final RestClient http;

    public ProdutoClient(@Value("${servicos.produtos.url}") String baseUrl) {
        this.http = RestClient.create(baseUrl);
    }

    public ProdutoDTO buscar(Long id) {
        try {
            return http.get().uri("/produtos/{id}", id).retrieve().body(ProdutoDTO.class);
        } catch (HttpClientErrorException e) {
            throw traduzir(e, id);
        } catch (ResourceAccessException e) {
            throw new ServicoIndisponivelException("Serviço de produtos indisponível no momento");
        }
    }

    public void baixarEstoque(Long id, int quantidade) {
        try {
            http.post().uri("/produtos/{id}/baixa-estoque", id)
                    .body(Map.of("quantidade", quantidade)).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw traduzir(e, id);
        } catch (ResourceAccessException e) {
            throw new ServicoIndisponivelException("Serviço de produtos indisponível no momento");
        }
    }

    private RuntimeException traduzir(HttpClientErrorException e, Long id) {
        if (e.getStatusCode().value() == 404)
            return new RecursoNaoEncontradoException("Produto " + id + " não existe");
        if (e.getStatusCode().value() == 409)
            return new ConflitoException("Estoque insuficiente para o produto " + id);
        return new ServicoIndisponivelException("Erro ao consultar o serviço de produtos");
    }
}
