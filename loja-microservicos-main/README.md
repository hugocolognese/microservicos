# Loja Microserviços

Trabalho da Segunda Unidade de Arquitetura de Software (UCSAL). Sistema de vendas dividido em três microserviços Spring Boot que se comunicam por APIs REST.

| Serviço | Porta | Responsabilidade |
|---|---|---|
| clientes-service | 8081 | Cadastro de clientes |
| produtos-service | 8082 | Cadastro de produtos e controle de estoque |
| pedidos-service | 8083 | Registro de pedidos (consulta clientes e produtos) |

## Integrantes
- 
- 
- 
- 
- 

## Requisitos
- Java 17 ou superior
- Eclipse IDE com suporte a Maven
- Postman

## Como executar
1. Clone o repositório.
2. No Eclipse: File > Open Projects from File System > Directory, selecione a pasta do repositório e marque os três projetos.
3. Aguarde o Maven baixar as dependências.
4. Execute, nesta ordem, com Run As > Java Application:
   - `ClientesServiceApplication`
   - `ProdutosServiceApplication`
   - `PedidosServiceApplication`
5. Importe `postman_collection.json` no Postman e execute as pastas na ordem.

Cada serviço usa um banco H2 em memória, acessível em `http://localhost:808X/h2-console` (usuário `sa`, senha em branco).

## Documentação
A documentação técnica, com os diagramas de arquitetura e de classes, está em `DOCUMENTACAO.pdf`.
