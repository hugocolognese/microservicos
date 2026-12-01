# Roteiro da apresentação (~10 min, 5 pessoas)

Antes de entrar: suba os 3 serviços no Eclipse e deixe o Postman aberto com a coleção importada.

| # | Quem | Tempo | O que fazer |
|---|---|---|---|
| 1 | Pessoa 1 | 1,5 min | Problema e objetivo (seções 1 e 2 da doc). Mostrar o **diagrama de arquitetura**: 3 serviços, 3 portas, 3 bancos. |
| 2 | Pessoa 2 | 2 min | **Clientes (8081)** no Postman: criar (201), listar (200), atualizar (200), e-mail inválido (400), e-mail duplicado (409), id 999 (404). |
| 3 | Pessoa 3 | 2 min | **Produtos (8082)**: criar 2 produtos (201), preço negativo (400), inexistente (404). Abrir o código e mostrar a camada `controller → service (interface + impl) → repository`. |
| 4 | Pessoa 4 | 2,5 min | **Comunicação**: `POST /pedidos` (201), depois mostrar o estoque baixado no 8082. Mostrar os erros: cliente 999 (404), produto 999 (404), estoque insuficiente (409). Abrir o `PedidoServiceImpl.criar()` e o `ClienteClient` (RestClient). |
| 5 | Pessoa 5 | 2 min | **Falha de comunicação**: parar o clientes-service no Eclipse e tentar criar um pedido (503, mensagem tratada). Mostrar o `GlobalExceptionHandler` e o **diagrama de classes** (POO: encapsulamento em `Pedido.getTotal()`, interfaces, herança nas exceções). Terminar com `DELETE` (204). |

## Perguntas prováveis do professor
- **Por que são microserviços e não um monólito?** São 3 projetos, 3 processos, 3 portas e 3 bancos. A integração acontece só por HTTP.
- **Como o serviço de Pedidos sabe que o cliente existe?** Ele faz um GET real no 8081 pelo `ClienteClient`. Não há valor fixo.
- **E se o serviço de Produtos cair?** A `ResourceAccessException` vira 503 com uma mensagem amigável.
- **Por que guardar `nomeCliente` e `precoUnitario` no pedido?** É um retrato do momento da venda. Se o preço mudar depois, o pedido antigo continua certo.
- **Onde estão as regras de negócio?** No Service e nas entidades. O Controller só recebe o HTTP e repassa.
