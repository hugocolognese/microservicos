package br.ucsal.arq.clientes.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ErroResposta(LocalDateTime timestamp, int status, String erro, String mensagem, List<String> detalhes) {
    public static ErroResposta de(int status, String erro, String mensagem, List<String> detalhes) {
        return new ErroResposta(LocalDateTime.now(), status, erro, mensagem, detalhes);
    }
}
