package br.ifg.urt.frota_api.service;

import br.ifg.urt.frota_api.dto.dashboard.CustoVeiculoDTO;
import br.ifg.urt.frota_api.dto.dashboard.DashboardCustosDTO;
import br.ifg.urt.frota_api.dto.dashboard.ResumoFrotaDTO;
import br.ifg.urt.frota_api.dto.documento.DocumentoResponseDTO;
import br.ifg.urt.frota_api.dto.manutencao.AlertaManutencaoDTO;
import br.ifg.urt.frota_api.model.entity.Veiculo;
import br.ifg.urt.frota_api.model.enums.SituacaoVencimento;
import br.ifg.urt.frota_api.model.enums.StatusVeiculo;
import br.ifg.urt.frota_api.repository.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private static final long ANTECEDENCIA_KM = 500;
    private static final int ANTECEDENCIA_DIAS = 30;

    private final VeiculoRepository veiculoRepository;
    private final MotoristaRepository motoristaRepository;
    private final AbastecimentoRepository abastecimentoRepository;
    private final ManutencaoRepository manutencaoRepository;
    private final DocumentoRepository documentoRepository;
    private final ManutencaoService manutencaoService;
    private final DocumentoService documentoService;
    private final ViagemRepository viagemRepository;

    public DashboardService(VeiculoRepository veiculoRepository, MotoristaRepository motoristaRepository,
                            AbastecimentoRepository abastecimentoRepository, ManutencaoRepository manutencaoRepository,
                            DocumentoRepository documentoRepository, ManutencaoService manutencaoService,
                            DocumentoService documentoService, ViagemRepository viagemRepository) {
        this.veiculoRepository = veiculoRepository;
        this.motoristaRepository = motoristaRepository;
        this.abastecimentoRepository = abastecimentoRepository;
        this.manutencaoRepository = manutencaoRepository;
        this.documentoRepository = documentoRepository;
        this.manutencaoService = manutencaoService;
        this.documentoService = documentoService;
        this.viagemRepository = viagemRepository;
    }

    /** Custos por veículo no período: combustível + manutenção + documentos (seguro, IPVA, licenciamento). */
    @Cacheable(value = "dashboard", key = "'custos:' + #inicio + ':' + #fim")
    @Transactional(readOnly = true)
    public DashboardCustosDTO custos(LocalDate inicio, LocalDate fim) {
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("A data inicial deve ser anterior ou igual à final");
        }
        Map<Long, ResumoAbastecimentoPorVeiculo> abastecimentos = abastecimentoRepository.resumirPorVeiculo(inicio, fim)
                .stream().collect(Collectors.toMap(ResumoAbastecimentoPorVeiculo::getVeiculoId, Function.identity()));
        Map<Long, BigDecimal> manutencoes = porVeiculo(manutencaoRepository.somarCustoPorVeiculo(inicio, fim));
        Map<Long, BigDecimal> documentos = porVeiculo(documentoRepository.somarCustoPorVeiculo(inicio, fim));

        List<CustoVeiculoDTO> linhas = new ArrayList<>();
        for (Veiculo v : veiculoRepository.findAll()) {
            ResumoAbastecimentoPorVeiculo a = abastecimentos.get(v.getId());
            BigDecimal combustivel = a != null ? nvl(a.getTotal()) : BigDecimal.ZERO;
            BigDecimal manutencao = manutencoes.getOrDefault(v.getId(), BigDecimal.ZERO);
            BigDecimal docs = documentos.getOrDefault(v.getId(), BigDecimal.ZERO);
            BigDecimal total = combustivel.add(manutencao).add(docs);

            if (v.getStatus() == StatusVeiculo.INATIVO && total.signum() == 0) {
                continue; // veículo inativo sem custo no período não polui o dashboard
            }

            Long kmRodados = a != null && a.getKmMax() != null ? a.getKmMax() - a.getKmMin() : 0L;
            BigDecimal consumoMedio = null;
            if (a != null && a.getKmPercorridos() != null && a.getLitrosConsumidos() != null
                    && a.getLitrosConsumidos().signum() > 0) {
                consumoMedio = BigDecimal.valueOf(a.getKmPercorridos())
                        .divide(a.getLitrosConsumidos(), 2, RoundingMode.HALF_UP);
            }
            BigDecimal custoPorKm = kmRodados > 0
                    ? total.divide(BigDecimal.valueOf(kmRodados), 2, RoundingMode.HALF_UP) : null;

            linhas.add(new CustoVeiculoDTO(v.getId(), v.getPlaca().formatada(), v.getMarca() + " " + v.getModelo(),
                    escala(combustivel), escala(manutencao), escala(docs), escala(total),
                    a != null ? nvl(a.getLitros()) : BigDecimal.ZERO, kmRodados, consumoMedio, custoPorKm));
        }
        linhas.sort(Comparator.comparing(CustoVeiculoDTO::custoTotal).reversed());

        return new DashboardCustosDTO(inicio, fim,
                soma(linhas, CustoVeiculoDTO::custoTotal),
                soma(linhas, CustoVeiculoDTO::custoCombustivel),
                soma(linhas, CustoVeiculoDTO::custoManutencao),
                soma(linhas, CustoVeiculoDTO::custoDocumentos),
                linhas);
    }

    /** Números rápidos para os "cards" do topo do dashboard. */
    @Cacheable(value = "dashboard", key = "'resumo'")
    @Transactional(readOnly = true)
    public ResumoFrotaDTO resumo() {
        List<AlertaManutencaoDTO> alertas = manutencaoService.alertas(ANTECEDENCIA_KM, ANTECEDENCIA_DIAS);
        List<DocumentoResponseDTO> vencimentos = documentoService.vencimentos(ANTECEDENCIA_DIAS);
        return new ResumoFrotaDTO(
                veiculoRepository.countByStatus(StatusVeiculo.ATIVO),
                veiculoRepository.countByStatus(StatusVeiculo.EM_MANUTENCAO),
                viagemRepository.countByDataHoraDevolucaoIsNull(),
                motoristaRepository.countByAtivoTrue(),
                alertas.stream().filter(x -> x.situacao() == SituacaoVencimento.VENCIDO).count(),
                alertas.stream().filter(x -> x.situacao() == SituacaoVencimento.A_VENCER).count(),
                vencimentos.stream().filter(x -> x.diasParaVencer() < 0).count(),
                vencimentos.stream().filter(x -> x.diasParaVencer() >= 0).count());
    }

    private static Map<Long, BigDecimal> porVeiculo(List<CustoPorVeiculo> custos) {
        Map<Long, BigDecimal> mapa = new HashMap<>();
        custos.forEach(c -> mapa.put(c.getVeiculoId(), nvl(c.getTotal())));
        return mapa;
    }

    private static BigDecimal soma(List<CustoVeiculoDTO> linhas, Function<CustoVeiculoDTO, BigDecimal> campo) {
        return escala(linhas.stream().map(campo).reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    private static BigDecimal nvl(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private static BigDecimal escala(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
