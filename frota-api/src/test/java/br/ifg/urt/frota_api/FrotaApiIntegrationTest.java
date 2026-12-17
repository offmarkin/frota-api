package br.ifg.urt.frota_api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Testa o fluxo completo da API com banco H2 em memória. */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:frota-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false"
})
class FrotaApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private final LocalDate hoje = LocalDate.now();

    private ResultActions post(String url, String json) throws Exception {
        return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(url)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private long criarVeiculo(String placa, long km) throws Exception {
        String resposta = post("/api/v1/veiculos", """
                {"placa":"%s","marca":"Fiat","modelo":"Strada","ano":2023,"combustivel":"FLEX","kmAtual":%d}
                """.formatted(placa, km))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }

    private ResultActions abastecer(long veiculoId, long km, String litros, String valor, boolean cheio) throws Exception {
        return post("/api/v1/abastecimentos", """
                {"veiculoId":%d,"data":"%s","km":%d,"litros":%s,"valorTotal":%s,"tanqueCheio":%b}
                """.formatted(veiculoId, hoje, km, litros, valor, cheio));
    }

    @Test
    void cadastraVeiculoEValidaPlacaDuplicadaEInvalida() throws Exception {
        criarVeiculo("abc-1234", 1000);

        post("/api/v1/veiculos", """
                {"placa":"ABC1234","marca":"Fiat","modelo":"Uno","ano":2020,"combustivel":"FLEX","kmAtual":0}
                """).andExpect(status().isConflict());

        post("/api/v1/veiculos", """
                {"placa":"XX","marca":"Fiat","modelo":"Uno","ano":2020,"combustivel":"FLEX","kmAtual":0}
                """).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"));

        post("/api/v1/veiculos", """
                {"placa":"ABC1D23","marca":"","modelo":"Uno","ano":1800,"combustivel":"FLEX","kmAtual":0}
                """).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.marca").exists())
                .andExpect(jsonPath("$.campos.ano").value("Ano inválido"));

        mvc.perform(get("/api/v1/veiculos?page=0&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.veiculos", hasSize(1)))
                .andExpect(jsonPath("$._embedded.veiculos[0].placa").value("ABC-1234"))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void calculaConsumoPeloMetodoDoTanqueCheio() throws Exception {
        long id = criarVeiculo("BRA2E19", 10000);

        abastecer(id, 10100, "40", "240.00", true)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.consumoKmL").doesNotExist()); // primeiro tanque cheio: sem referência

        abastecer(id, 10300, "15", "90.00", false)                     // parcial
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.consumoKmL").doesNotExist());

        abastecer(id, 10600, "25", "150.00", true)                     // 500 km / (15 + 25) l = 12.5
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kmPercorridos").value(500))
                .andExpect(jsonPath("$.consumoKmL").value(12.5))
                .andExpect(jsonPath("$.precoPorLitro").value(6.0))
                .andExpect(jsonPath("$._links.veiculo.href").exists());

        abastecer(id, 10500, "10", "60.00", true)                       // km voltou
                .andExpect(status().isUnprocessableContent());

        mvc.perform(get("/api/v1/veiculos/" + id))
                .andExpect(jsonPath("$.kmAtual").value(10600));

        mvc.perform(get("/api/v1/dashboard/custos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.custoTotalFrota").value(480.0))
                .andExpect(jsonPath("$.veiculos[0].consumoMedioKmL").value(12.5))
                .andExpect(jsonPath("$.veiculos[0].kmRodados").value(500));
    }

    @Test
    void geraAlertaDeManutencaoPorKmESomeAposNovaRevisao() throws Exception {
        long id = criarVeiculo("QWE9876", 20000);

        post("/api/v1/manutencoes", """
                {"veiculoId":%d,"tipo":"PREVENTIVA","servico":"Troca de óleo","data":"%s","km":20000,
                 "custo":300.00,"intervaloKm":1000,"intervaloMeses":6}
                """.formatted(id, hoje)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.proximaKm").value(21000));

        mvc.perform(get("/api/v1/manutencoes/alertas")).andExpect(jsonPath("$", hasSize(0)));

        abastecer(id, 20700, "30", "180.00", true).andExpect(status().isCreated());
        mvc.perform(get("/api/v1/manutencoes/alertas?antecedenciaKm=500"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].situacao").value("A_VENCER"))
                .andExpect(jsonPath("$[0].kmRestantes").value(300));

        abastecer(id, 21200, "30", "180.00", true).andExpect(status().isCreated());
        mvc.perform(get("/api/v1/manutencoes/alertas"))
                .andExpect(jsonPath("$[0].situacao").value("VENCIDO"));

        // nova troca de óleo: o alerta antigo deixa de valer
        post("/api/v1/manutencoes", """
                {"veiculoId":%d,"tipo":"PREVENTIVA","servico":"troca de óleo","data":"%s","km":21200,
                 "custo":320.00,"intervaloKm":10000}
                """.formatted(id, hoje)).andExpect(status().isCreated());
        mvc.perform(get("/api/v1/manutencoes/alertas")).andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(get("/api/v1/dashboard/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.veiculosAtivos").value(1));
    }

    @Test
    void controlaVencimentoDeDocumentos() throws Exception {
        long veiculo = criarVeiculo("JKL4567", 0);
        String motorista = post("/api/v1/motoristas", """
                {"nome":"Maria Souza","cpf":"529.982.247-25","cnhNumero":"01234567890","cnhCategoria":"B"}
                """).andExpect(status().isCreated())
                .andExpect(jsonPath("$.cpf").value("529.982.247-25"))
                .andReturn().getResponse().getContentAsString();
        long motoristaId = ((Number) JsonPath.read(motorista, "$.id")).longValue();

        post("/api/v1/documentos", """
                {"tipo":"SEGURO","dataEmissao":"%s","dataVencimento":"%s","valor":2800.00,"veiculoId":%d}
                """.formatted(hoje.minusYears(1), hoje.plusDays(10), veiculo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.situacao").value("A_VENCER"));

        post("/api/v1/documentos", """
                {"tipo":"CNH","dataEmissao":"%s","dataVencimento":"%s","motoristaId":%d}
                """.formatted(hoje.minusYears(5), hoje.minusDays(3), motoristaId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.situacao").value("VENCIDO"));

        // CNH sem motorista -> regra de negócio
        post("/api/v1/documentos", """
                {"tipo":"CNH","dataEmissao":"%s","dataVencimento":"%s","veiculoId":%d}
                """.formatted(hoje, hoje.plusYears(5), veiculo))
                .andExpect(status().isUnprocessableContent());

        // vencimento antes da emissão -> validação
        post("/api/v1/documentos", """
                {"tipo":"IPVA","dataEmissao":"%s","dataVencimento":"%s","veiculoId":%d}
                """.formatted(hoje, hoje.minusDays(1), veiculo))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/api/v1/documentos/vencimentos?dias=30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.documentos", hasSize(2)))
                .andExpect(jsonPath("$._embedded.documentos[0].tipo").value("CNH"));

        // renovou o seguro: o antigo sai da lista
        post("/api/v1/documentos", """
                {"tipo":"SEGURO","dataEmissao":"%s","dataVencimento":"%s","valor":3000.00,"veiculoId":%d}
                """.formatted(hoje, hoje.plusYears(1), veiculo)).andExpect(status().isCreated());
        mvc.perform(get("/api/v1/documentos/vencimentos?dias=30"))
                .andExpect(jsonPath("$._embedded.documentos", hasSize(1)));

        mvc.perform(get("/api/v1/dashboard/custos?inicio=%s&fim=%s".formatted(hoje.minusYears(2), hoje)))
                .andExpect(jsonPath("$.custoDocumentos").value(5800.0));
    }

    @Test
    void expoeDocumentacaoOpenApi() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Frota API"));
    }

    @Test
    void bloqueiaAbastecimentoComMotoristaDeCnhVencidaOuSemCnh() throws Exception {
        long veiculo = criarVeiculo("ZXC1A23", 1000);
        String motorista = post("/api/v1/motoristas", """
                {"nome":"João Lima","cpf":"529.982.247-25","cnhNumero":"11122233344","cnhCategoria":"B"}
                """).andReturn().getResponse().getContentAsString();
        long motoristaId = ((Number) JsonPath.read(motorista, "$.id")).longValue();
        String json = """
                {"veiculoId":%d,"motoristaId":%d,"data":"%s","km":%d,"litros":30,"valorTotal":180.00,"tanqueCheio":true}
                """;

        // sem CNH cadastrada
        post("/api/v1/abastecimentos", json.formatted(veiculo, motoristaId, hoje, 1100))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail", containsString("não tem CNH cadastrada")));

        // CNH vencida
        post("/api/v1/documentos", """
                {"tipo":"CNH","dataEmissao":"%s","dataVencimento":"%s","motoristaId":%d}
                """.formatted(hoje.minusYears(5), hoje.minusDays(1), motoristaId)).andExpect(status().isCreated());
        post("/api/v1/abastecimentos", json.formatted(veiculo, motoristaId, hoje, 1100))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail", containsString("venceu em")));

        // abastecimento de data em que a CNH ainda valia passa
        post("/api/v1/abastecimentos", json.formatted(veiculo, motoristaId, hoje.minusDays(2), 1100))
                .andExpect(status().isCreated());

        // renovou a CNH: libera
        post("/api/v1/documentos", """
                {"tipo":"CNH","dataEmissao":"%s","dataVencimento":"%s","motoristaId":%d}
                """.formatted(hoje, hoje.plusYears(10), motoristaId)).andExpect(status().isCreated());
        post("/api/v1/abastecimentos", json.formatted(veiculo, motoristaId, hoje, 1200))
                .andExpect(status().isCreated());
    }

    private long criarMotoristaHabilitado(String nome, String cpf, String cnh, LocalDate vencimentoCnh) throws Exception {
        String resposta = post("/api/v1/motoristas", """
                {"nome":"%s","cpf":"%s","cnhNumero":"%s","cnhCategoria":"B"}
                """.formatted(nome, cpf, cnh)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(resposta, "$.id")).longValue();
        post("/api/v1/documentos", """
                {"tipo":"CNH","dataEmissao":"%s","dataVencimento":"%s","motoristaId":%d}
                """.formatted(vencimentoCnh.minusYears(10), vencimentoCnh, id)).andExpect(status().isCreated());
        return id;
    }

    @Test
    void registraRetiradaEDevolucaoComRegras() throws Exception {
        long carro = criarVeiculo("VGM1B23", 5000);
        long outroCarro = criarVeiculo("VGM4C56", 100);
        long ana = criarMotoristaHabilitado("Ana Costa", "529.982.247-25", "11111111111", hoje.plusYears(3));
        long bruno = criarMotoristaHabilitado("Bruno Reis", "111.444.777-35", "22222222222", hoje.plusYears(3));
        long carlos = criarMotoristaHabilitado("Carlos Dias", "390.533.447-05", "33333333333", hoje.minusDays(5));

        // retirada sem informar km: usa o km atual do veículo
        String resposta = post("/api/v1/viagens", """
                {"veiculoId":%d,"motoristaId":%d,"destino":"Goiânia"}
                """.formatted(carro, ana))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kmInicial").value(5000))
                .andExpect(jsonPath("$.situacao").value("EM_ANDAMENTO"))
                .andExpect(jsonPath("$._links.devolver.href").exists())
                .andReturn().getResponse().getContentAsString();
        long viagem = ((Number) JsonPath.read(resposta, "$.id")).longValue();

        // veículo já em uso
        post("/api/v1/viagens", """
                {"veiculoId":%d,"motoristaId":%d}
                """.formatted(carro, bruno))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("já está em uso por Ana Costa")));

        // motorista que ainda não devolveu outro veículo
        post("/api/v1/viagens", """
                {"veiculoId":%d,"motoristaId":%d}
                """.formatted(outroCarro, ana))
                .andExpect(status().isConflict());

        // CNH vencida
        post("/api/v1/viagens", """
                {"veiculoId":%d,"motoristaId":%d}
                """.formatted(outroCarro, carlos))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail", containsString("venceu em")));

        // km final menor que o inicial
        mvc.perform(patch("/api/v1/viagens/" + viagem + "/devolucao").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kmFinal\":4000}"))
                .andExpect(status().isUnprocessableContent());

        mvc.perform(get("/api/v1/dashboard/resumo")).andExpect(jsonPath("$.veiculosEmUso").value(1));

        // devolução
        mvc.perform(patch("/api/v1/viagens/" + viagem + "/devolucao").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kmFinal\":5270,\"observacao\":\"Tudo certo\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("FINALIZADA"))
                .andExpect(jsonPath("$.kmPercorridos").value(270))
                .andExpect(jsonPath("$.dataHoraDevolucao").exists())
                .andExpect(jsonPath("$._links.devolver").doesNotExist());

        mvc.perform(get("/api/v1/veiculos/" + carro)).andExpect(jsonPath("$.kmAtual").value(5270));

        // devolveu: veículo liberado para outro motorista
        post("/api/v1/viagens", """
                {"veiculoId":%d,"motoristaId":%d}
                """.formatted(carro, bruno)).andExpect(status().isCreated());

        // tabela para o front: paginada e filtrável
        mvc.perform(get("/api/v1/viagens?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.viagens", hasSize(2)))
                .andExpect(jsonPath("$._embedded.viagens[0].motoristaNome").value("Bruno Reis"))
                .andExpect(jsonPath("$.page.totalElements").value(2));
        mvc.perform(get("/api/v1/viagens?emAndamento=false"))
                .andExpect(jsonPath("$._embedded.viagens", hasSize(1)))
                .andExpect(jsonPath("$._embedded.viagens[0].placa").value("VGM1B23"));
        mvc.perform(get("/api/v1/viagens?motoristaId=" + ana))
                .andExpect(jsonPath("$._embedded.viagens", hasSize(1)));
    }
}
