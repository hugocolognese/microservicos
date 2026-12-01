# Loja Microserviços — Documentação Técnica

**Disciplina:** Arquitetura de Software — UCSAL — Segunda Unidade
**Integrantes:** _(preencher os 5 nomes)_

## 1. Problema
Pequenas lojas controlam clientes, produtos e pedidos em planilhas soltas. Isso gera vendas de produtos sem estoque e pedidos para clientes que não estão cadastrados.

## 2. Objetivo e funcionalidades
Ter um sistema de vendas distribuído em que cada domínio é um serviço independente. As funcionalidades são:
- CRUD de clientes, com e-mail único.
- CRUD de produtos, com controle de estoque.
- Registro de pedidos. O sistema valida o cliente e os produtos nos outros serviços, confere o estoque, baixa o estoque e calcula o total.
- Atualização do status do pedido (CRIADO, PAGO, ENVIADO, CANCELADO).

## 3. Microserviços

| Serviço | Porta | Banco | Responsabilidade |
|---|---|---|---|
| clientes-service | 8081 | H2 `clientesdb` | Cadastro e consulta de clientes |
| produtos-service | 8082 | H2 `produtosdb` | Cadastro de produtos, preço e estoque |
| pedidos-service | 8083 | H2 `pedidosdb` | Pedidos e itens; orquestra a operação de venda |

Cada serviço é um projeto Spring Boot separado, com seu próprio `pom.xml`, seu `application.properties`, sua porta e seu banco. Um serviço pode subir ou parar sem afetar os outros.

## 4. Comunicação entre microserviços
O `pedidos-service` usa o **RestClient** do Spring, com HTTP síncrono e JSON. As classes responsáveis são `ClienteClient` e `ProdutoClient`, no pacote `client`. As URLs ficam no `application.properties`.

Fluxo do `POST /pedidos`:
1. Recebe `clienteId` e a lista de itens.
2. Faz `GET http://localhost:8081/clientes/{id}`. Se a resposta for 404, o pedido é recusado com **404**.
3. Para cada item, faz `GET http://localhost:8082/produtos/{id}`. Se o produto não existir, devolve **404**. Se o estoque não bastar, devolve **409**.
4. Para cada item, faz `POST http://localhost:8082/produtos/{id}/baixa-estoque`.
5. Salva o pedido com o nome do cliente, o preço unitário e o total, e devolve **201**.
6. Se um serviço estiver fora do ar, a `ResourceAccessException` é convertida em **503** com uma mensagem clara.

Nenhum serviço acessa as classes ou o banco de outro. O `pedidos-service` tem os próprios DTOs (`ClienteDTO`, `ProdutoDTO`), que copiam apenas o contrato público das APIs.

## 5. Endpoints

**clientes-service (8081)**
| Método | URL | Finalidade | Códigos |
|---|---|---|---|
| GET | /clientes | Listar | 200 |
| GET | /clientes/{id} | Buscar | 200, 404 |
| POST | /clientes | Criar | 201, 400, 409 |
| PUT | /clientes/{id} | Atualizar | 200, 400, 404, 409 |
| DELETE | /clientes/{id} | Excluir | 204, 404 |

**produtos-service (8082)**
| Método | URL | Finalidade | Códigos |
|---|---|---|---|
| GET | /produtos | Listar | 200 |
| GET | /produtos/{id} | Buscar | 200, 404 |
| POST | /produtos | Criar | 201, 400 |
| PUT | /produtos/{id} | Atualizar | 200, 400, 404 |
| DELETE | /produtos/{id} | Excluir | 204, 404 |
| POST | /produtos/{id}/baixa-estoque | Baixar estoque (usado pelo serviço de pedidos) | 200, 400, 404, 409 |

**pedidos-service (8083)**
| Método | URL | Finalidade | Códigos |
|---|---|---|---|
| GET | /pedidos?clienteId= | Listar (filtro opcional) | 200 |
| GET | /pedidos/{id} | Buscar | 200, 404 |
| POST | /pedidos | Criar (integra os 3 serviços) | 201, 400, 404, 409, 503 |
| PUT | /pedidos/{id}/status | Alterar status | 200, 400, 404, 409 |
| DELETE | /pedidos/{id} | Excluir | 204, 404 |

Formato padrão de erro:
```json
{ "timestamp": "...", "status": 400, "erro": "Bad Request", "mensagem": "Dados inválidos", "detalhes": ["email: deve ser um e-mail válido"] }
```

## 6. Organização em camadas
Todos os serviços seguem a mesma estrutura de pacotes:
- `controller`: recebe o HTTP, aplica `@Valid` e devolve `ResponseEntity` com o código certo. Não tem regra de negócio.
- `service`: uma **interface** (`ClienteService`, por exemplo) e uma implementação (`ClienteServiceImpl`). É onde ficam as regras de negócio.
- `repository`: interfaces que estendem `JpaRepository`.
- `model`: entidades JPA com atributos privados e encapsulados. As regras próprias do objeto ficam na entidade: `Produto.baixarEstoque()`, `Pedido.getTotal()`, `Pedido.alterarStatus()`.
- `dto`: records de Request e Response, para não expor as entidades.
- `exception`: exceções de negócio e um `@RestControllerAdvice` global.
- `client` (só no serviço de pedidos): comunicação HTTP com os outros serviços.

Conceitos de POO aplicados:
- **Encapsulamento:** atributos privados; o estado só muda por métodos de negócio.
- **Abstração e interfaces:** cada service tem uma interface e uma implementação.
- **Herança:** as exceções estendem `RuntimeException`.
- **Polimorfismo:** o handler global trata cada tipo de exceção de um jeito.
- **Baixo acoplamento:** injeção por construtor.

## 7. Tecnologias
Java 17, Spring Boot 3.3.5 (Web, Data JPA, Validation), H2 em memória, Maven, Eclipse IDE e Postman.

## 8. Como executar no Eclipse
1. Abra *File → Import → Maven → Existing Maven Projects* e selecione a pasta `loja-microservicos`. Os 3 projetos aparecem; marque todos.
2. Espere o Maven baixar as dependências. Se precisar, use *botão direito no projeto → Maven → Update Project*.
3. Rode cada `*ServiceApplication.java` com *Run As → Java Application*, nesta ordem: Clientes (8081), Produtos (8082), Pedidos (8083).
4. No Postman, importe `postman_collection.json` e execute as pastas 1, 2 e 3 em ordem.
5. Para ver os bancos (opcional), abra `http://localhost:808X/h2-console`. A JDBC URL é `jdbc:h2:mem:clientesdb` (ou `produtosdb`, `pedidosdb`), o usuário é `sa` e a senha fica vazia.

## 9. Diagrama de arquitetura
```mermaid
flowchart LR
    U[Postman / Cliente HTTP]
    subgraph C[clientes-service :8081]
      C1[API /clientes] --> CDB[(H2 clientesdb)]
    end
    subgraph P[produtos-service :8082]
      P1[API /produtos] --> PDB[(H2 produtosdb)]
    end
    subgraph D[pedidos-service :8083]
      D1[API /pedidos] --> DDB[(H2 pedidosdb)]
    end
    U --> C1
    U --> P1
    U --> D1
    D1 -- "GET /clientes/{id} (RestClient)" --> C1
    D1 -- "GET /produtos/{id}\nPOST /produtos/{id}/baixa-estoque" --> P1
```

## 10. Diagrama de classes UML (pedidos-service)
```mermaid
classDiagram
    class PedidoController {
      -PedidoService service
      +listar(Long) List~PedidoResponse~
      +buscar(Long) PedidoResponse
      +criar(PedidoRequest) ResponseEntity
      +atualizarStatus(Long, StatusRequest) PedidoResponse
      +excluir(Long) ResponseEntity
    }
    class PedidoService {
      <<interface>>
      +listar(Long)
      +buscar(Long)
      +criar(PedidoRequest)
      +atualizarStatus(Long, StatusRequest)
      +excluir(Long)
    }
    class PedidoServiceImpl
    class PedidoRepository {
      <<interface>>
      +findByClienteId(Long) List~Pedido~
    }
    class ClienteClient { +buscar(Long) ClienteDTO }
    class ProdutoClient { +buscar(Long) ProdutoDTO
      +baixarEstoque(Long, int) }
    class Pedido {
      -Long id
      -Long clienteId
      -String nomeCliente
      -LocalDateTime dataCriacao
      -StatusPedido status
      +adicionarItem(ItemPedido)
      +getTotal() BigDecimal
      +alterarStatus(StatusPedido)
    }
    class ItemPedido {
      -Long produtoId
      -String nomeProduto
      -Integer quantidade
      -BigDecimal precoUnitario
      +getSubtotal() BigDecimal
    }
    class StatusPedido { <<enumeration>> CRIADO PAGO ENVIADO CANCELADO }
    PedidoController --> PedidoService
    PedidoServiceImpl ..|> PedidoService
    PedidoServiceImpl --> PedidoRepository
    PedidoServiceImpl --> ClienteClient
    PedidoServiceImpl --> ProdutoClient
    Pedido "1" *-- "1..*" ItemPedido
    Pedido --> StatusPedido
```
> Para colar como imagem na doc final, use https://mermaid.live: cole o bloco e exporte em PNG.
