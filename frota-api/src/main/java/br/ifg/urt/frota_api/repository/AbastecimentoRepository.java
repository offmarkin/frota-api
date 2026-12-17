package br.ifg.urt.frota_api.repository;

import br.ifg.urt.frota_api.model.entity.Abastecimento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AbastecimentoRepository extends JpaRepository<Abastecimento, Long> {

    @EntityGraph(attributePaths = {"veiculo", "motorista"})
    Page<Abastecimento> findByVeiculoId(Long veiculoId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"veiculo", "motorista"})
    Page<Abastecimento> findAll(Pageable pageable);

    /** Maior km já registrado para o veículo (para impedir hodômetro "voltando"). */
    @Query("select max(a.km) from Abastecimento a where a.veiculo.id = :veiculoId")
    Optional<Long> findUltimoKm(@Param("veiculoId") Long veiculoId);

    /** Último abastecimento com tanque cheio antes de um km. */
    Optional<Abastecimento> findFirstByVeiculoIdAndTanqueCheioTrueAndKmLessThanOrderByKmDesc(Long veiculoId, Long km);

    /** Soma dos litros dos abastecimentos parciais entre dois tanques cheios. */
    @Query("""
            select coalesce(sum(a.litros), 0) from Abastecimento a
            where a.veiculo.id = :veiculoId and a.km > :kmInicial and a.km < :kmFinal
            """)
    BigDecimal somarLitrosEntre(@Param("veiculoId") Long veiculoId,
                                @Param("kmInicial") Long kmInicial,
                                @Param("kmFinal") Long kmFinal);

    @Query("""
            select a.veiculo.id as veiculoId,
                   sum(a.valorTotal) as total,
                   sum(a.litros) as litros,
                   min(a.km) as kmMin,
                   max(a.km) as kmMax,
                   sum(a.kmPercorridos) as kmPercorridos,
                   sum(a.litrosConsumidos) as litrosConsumidos
            from Abastecimento a
            where a.data between :inicio and :fim
            group by a.veiculo.id
            """)
    List<ResumoAbastecimentoPorVeiculo> resumirPorVeiculo(@Param("inicio") LocalDate inicio,
                                                          @Param("fim") LocalDate fim);
}
