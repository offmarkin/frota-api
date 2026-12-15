package br.ifg.urt.frota_api.repository;

import br.ifg.urt.frota_api.model.entity.Documento;
import br.ifg.urt.frota_api.model.enums.TipoDocumento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DocumentoRepository extends JpaRepository<Documento, Long> {

    @Override
    @EntityGraph(attributePaths = {"veiculo", "motorista"})
    Page<Documento> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"veiculo", "motorista"})
    Page<Documento> findByTipo(TipoDocumento tipo, Pageable pageable);

    @EntityGraph(attributePaths = {"veiculo", "motorista"})
    Page<Documento> findByVeiculoId(Long veiculoId, Pageable pageable);

    @EntityGraph(attributePaths = {"veiculo", "motorista"})
    Page<Documento> findByMotoristaId(Long motoristaId, Pageable pageable);

    /**
     * Documentos "vigentes": para cada (tipo, veículo/motorista) só o de vencimento mais distante.
     * Assim, quando o seguro é renovado (novo documento), o antigo deixa de gerar alerta.
     * Veículos inativos e motoristas desligados ficam de fora.
     */
    @Query("""
            select d from Documento d
            left join fetch d.veiculo v
            left join fetch d.motorista mo
            where (v is null or v.status <> br.ifg.urt.frota_api.model.enums.StatusVeiculo.INATIVO)
              and (mo is null or mo.ativo = true)
              and not exists (
                  select 1 from Documento d2
                  where d2.tipo = d.tipo
                    and ((d.veiculo is not null and d2.veiculo = d.veiculo)
                      or (d.motorista is not null and d2.motorista = d.motorista))
                    and d2.dataVencimento > d.dataVencimento
              )
            order by d.dataVencimento
            """)
    List<Documento> findVigentes();

    /** CNH mais recente do motorista (a de vencimento mais distante). */
    Optional<Documento> findFirstByMotoristaIdAndTipoOrderByDataVencimentoDesc(Long motoristaId, TipoDocumento tipo);

    @Query("""
            select d.veiculo.id as veiculoId, sum(d.valor) as total
            from Documento d
            where d.veiculo is not null and d.valor is not null
              and d.dataEmissao between :inicio and :fim
            group by d.veiculo.id
            """)
    List<CustoPorVeiculo> somarCustoPorVeiculo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
