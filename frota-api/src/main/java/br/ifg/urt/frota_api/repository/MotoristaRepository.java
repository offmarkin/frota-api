package br.ifg.urt.frota_api.repository;

import br.ifg.urt.frota_api.model.entity.Motorista;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MotoristaRepository extends JpaRepository<Motorista, Long> {

    boolean existsByCpfValor(String cpf);

    boolean existsByCpfValorAndIdNot(String cpf, Long id);

    boolean existsByCnhNumero(String cnhNumero);

    boolean existsByCnhNumeroAndIdNot(String cnhNumero, Long id);

    Page<Motorista> findByAtivo(boolean ativo, Pageable pageable);

    long countByAtivoTrue();
}
