package br.ifg.urt.frota_api.repository;

import br.ifg.urt.frota_api.model.entity.Manutencao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ManutencaoRepository extends JpaRepository<Manutencao, Long> {

    @EntityGraph(attributePaths = "veiculo")
    Page<Manutencao> findByVeiculoId(Long veiculoId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "veiculo")
    Page<Manutencao> findAll(Pageable pageable);

    /**
     * Para cada (veículo, serviço) pega só a manutenção mais recente que tenha próxima revisão
     * agendada. Assim, ao registrar uma nova troca de óleo, o alerta da anterior some sozinho.
     */
    @Query("""
            select m from Manutencao m join fetch m.veiculo v
            where v.status <> br.ifg.urt.frota_api.model.enums.StatusVeiculo.INATIVO
              and (m.proximaKm is not null or m.proximaData is not null)
              and not exists (
                  select 1 from Manutencao m2
                  where m2.veiculo = m.veiculo
                    and lower(m2.servico) = lower(m.servico)
                    and (m2.data > m.data or (m2.data = m.data and m2.id > m.id))
              )
            """)
    List<Manutencao> findPlanosVigentes();

    @Query("""
            select m.veiculo.id as veiculoId, sum(m.custo) as total
            from Manutencao m
            where m.data between :inicio and :fim
            group by m.veiculo.id
            """)
    List<CustoPorVeiculo> somarCustoPorVeiculo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
