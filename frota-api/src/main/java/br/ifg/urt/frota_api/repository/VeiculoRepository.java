package br.ifg.urt.frota_api.repository;

import br.ifg.urt.frota_api.model.entity.Veiculo;
import br.ifg.urt.frota_api.model.enums.StatusVeiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    boolean existsByPlacaValor(String placa);

    boolean existsByPlacaValorAndIdNot(String placa, Long id);

    Page<Veiculo> findByStatus(StatusVeiculo status, Pageable pageable);

    long countByStatus(StatusVeiculo status);

    /** Trava a linha do veículo: evita que duas retiradas simultâneas peguem o mesmo carro. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Veiculo v where v.id = :id")
    Optional<Veiculo> findByIdParaAtualizacao(@Param("id") Long id);
}
