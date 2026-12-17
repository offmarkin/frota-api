package br.ifg.urt.frota_api.repository;

import br.ifg.urt.frota_api.model.entity.Viagem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ViagemRepository extends JpaRepository<Viagem, Long> {

    /** Listagem com filtros opcionais (null = ignora o filtro). */
    @EntityGraph(attributePaths = {"veiculo", "motorista"})
    @Query("""
            select v from Viagem v
            where (:veiculoId is null or v.veiculo.id = :veiculoId)
              and (:motoristaId is null or v.motorista.id = :motoristaId)
              and (:emAndamento is null
                   or (:emAndamento = true and v.dataHoraDevolucao is null)
                   or (:emAndamento = false and v.dataHoraDevolucao is not null))
            """)
    Page<Viagem> buscar(@Param("veiculoId") Long veiculoId,
                        @Param("motoristaId") Long motoristaId,
                        @Param("emAndamento") Boolean emAndamento,
                        Pageable pageable);

    Optional<Viagem> findFirstByVeiculoIdAndDataHoraDevolucaoIsNull(Long veiculoId);

    Optional<Viagem> findFirstByMotoristaIdAndDataHoraDevolucaoIsNull(Long motoristaId);

    long countByDataHoraDevolucaoIsNull();
}
