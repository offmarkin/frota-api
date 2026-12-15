package br.ifg.urt.frota_api.repository;

import br.ifg.urt.frota_api.model.entity.Veiculo;
import br.ifg.urt.frota_api.model.enums.StatusVeiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    boolean existsByPlacaValor(String placa);

    boolean existsByPlacaValorAndIdNot(String placa, Long id);

    Page<Veiculo> findByStatus(StatusVeiculo status, Pageable pageable);

    long countByStatus(StatusVeiculo status);
}
