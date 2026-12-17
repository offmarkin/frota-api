# Frota API

API REST para controle de frotas com **Java 21 + Spring Boot 4.2**.

Aplica os conceitos das aulas: camadas (Controller → Service → Repository), **DTOs com records + MapStruct**,
**Bean Validation**, **Value Objects** (`Placa`, `Cpf`), **Swagger/OpenAPI**, **paginação (Pageable)**,
**cache com Caffeine (@Cacheable/@CacheEvict)** e **HATEOAS** (assemblers com links).

## Como rodar

```bash
./mvnw spring-boot:run      # ou: mvn spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Por padrão usa **H2 em arquivo** (`./data/frota`), perfil `dev`.

Com PostgreSQL:

```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

Testes: `mvn test` (testes unitários dos VOs + testes de integração do fluxo completo com MockMvc).

O arquivo `requests.http` tem exemplos prontos de todas as chamadas.

## Endpoints (`/api/v1`)

| Recurso | Endpoints |
|---|---|
| Veículos | `GET /veiculos` (paginado, `?status=`), `GET /veiculos/{id}`, `POST`, `PUT /{id}`, `PATCH /{id}/status`, `DELETE /{id}` (inativa) |
| Motoristas | `GET /motoristas` (`?ativo=`), `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` (inativa) |
| Abastecimentos | `GET /abastecimentos` (`?veiculoId=`), `GET /{id}`, `POST`, `DELETE /{id}` (só o mais recente) |
| Manutenções | `GET /manutencoes` (`?veiculoId=`), `GET /alertas?antecedenciaKm=500&antecedenciaDias=15`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| Documentos | `GET /documentos` (`?tipo=&veiculoId=&motoristaId=`), `GET /vencimentos?dias=30`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| Viagens | `GET /viagens` (paginado, `?veiculoId=&motoristaId=&emAndamento=`), `GET /{id}`, `POST` (retirada), `PATCH /{id}/devolucao`, `DELETE /{id}` (cancela retirada aberta) |
| Dashboard | `GET /dashboard/custos?inicio=&fim=`, `GET /dashboard/resumo` |

## Regras de negócio implementadas

- **Placa**: aceita padrão antigo (`ABC-1234`) e Mercosul (`ABC1D23`), normaliza e não deixa duplicar (409).
- **CPF**: valida dígitos verificadores; CPF e CNH únicos.
- **Exclusão lógica**: veículos e motoristas são inativados, não apagados (preserva o histórico de custos).
- **Hodômetro só avança**: abastecimento com km menor ou igual ao último é recusado (422). Abastecimentos e manutenções atualizam o `kmAtual` do veículo.
- **Motorista com CNH vencida é bloqueado**: ao lançar um abastecimento com `motoristaId`, a API (e também a retirada de viagens) exige CNH cadastrada (em `/documentos`, tipo `CNH`) e válida na data do abastecimento; senão responde 422. Tolerância configurável em `app.cnh.tolerancia-dias` (padrão 0).
- **Viagens (retirada e devolução)**: registra quem pegou o veículo, quando e com quantos km, e quando devolveu. Na retirada a API recusa veículo já em uso (409, dizendo com quem está), veículo inativo ou em manutenção (422), motorista com CNH vencida (422) e motorista que ainda não devolveu outro veículo (409). Se `kmInicial` e as datas forem omitidos, usa o km atual do veículo e a hora atual. Na devolução, o km final não pode ser menor que o inicial, e o km do veículo é atualizado. A linha do veículo é travada (lock pessimista) para duas retiradas simultâneas não pegarem o mesmo carro.
- **Consumo (km/l) pelo método do tanque cheio**: quando o tanque é completado, `consumo = km rodados desde o último tanque cheio / litros colocados desde então (parciais + este)`. É o método mais confiável, porque abastecimento parcial sozinho não diz quanto foi gasto.
- **Alertas de manutenção por km OU data** (o que vier primeiro): ao registrar uma manutenção, informe `intervaloKm` e/ou `intervaloMeses`. O alerta considera só a revisão mais recente de cada serviço por veículo, então ao registrar a nova troca de óleo o alerta antigo some sozinho.
- **Documentos**: CNH pertence ao motorista; licenciamento, seguro, IPVA pertencem ao veículo. Renovar = cadastrar um novo documento (o histórico fica). Situação: `VENCIDO`, `A_VENCER`, `EM_DIA`.
- **Dashboard de custos**: combustível + manutenção + documentos por veículo no período, com consumo médio ponderado e custo por km, ordenado do mais caro. Resultado em cache (Caffeine, 10 min) e invalidado a cada escrita.
- **Erros padronizados (RFC 9457 / ProblemDetail)**: 400 com lista de campos inválidos, 404, 409, 422.

## Estrutura

```
br.ifg.urt.frota_api
├── assembler     HATEOAS (RepresentationModelAssembler)
├── config        OpenAPI, CORS
├── controller    REST
├── dto           records de request/response por recurso
├── exception     exceções + @RestControllerAdvice
├── mapper        MapStruct (inclui conversão String <-> VO)
├── model
│   ├── entity    entidades JPA
│   ├── enums
│   └── vo        Value Objects (Placa, Cpf)
├── repository    Spring Data JPA (+ consultas agregadas do dashboard)
└── service       regras de negócio, @Transactional, cache
```
