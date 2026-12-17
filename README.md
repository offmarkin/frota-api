# Frota API

API REST para controle de frota de veículos, feita com **Java 21** e **Spring Boot**.

Permite cadastrar veículos e motoristas e registrar viagens, abastecimentos, manutenções e documentos, além de um dashboard de custos.

## Tecnologias

- Java 21
- Spring Boot (Web, Data JPA, Validation, Cache, HATEOAS)
- H2 (padrão) ou PostgreSQL
- MapStruct
- Swagger / OpenAPI

## Como rodar

```bash
./mvnw spring-boot:run
```

No Windows: `mvnw.cmd spring-boot:run`

A API sobe em `http://localhost:8080`.

## Documentação

- Swagger UI: http://localhost:8080/swagger-ui.html
- Exemplos de requisições: arquivo `requests.http`

## Principais endpoints (`/api/v1`)

| Recurso | Rota |
|---|---|
| Veículos | `/veiculos` |
| Motoristas | `/motoristas` |
| Viagens | `/viagens` |
| Abastecimentos | `/abastecimentos` |
| Manutenções | `/manutencoes` |
| Documentos | `/documentos` |
| Dashboard | `/dashboard` |

## Testes

```bash
./mvnw test
```
