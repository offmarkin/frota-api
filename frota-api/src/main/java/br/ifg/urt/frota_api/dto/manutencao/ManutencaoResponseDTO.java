package br.ifg.urt.frota_api.dto.manutencao;

import br.ifg.urt.frota_api.model.enums.TipoManutencao;
import org.springframework.hateoas.server.core.Relation;

import java.math.BigDecimal;
import java.time.LocalDate;

@Relation(collectionRelation = "manutencoes")
public record ManutencaoResponseDTO(
        Long id,
        Long veiculoId,
        String placa,
        TipoManutencao tipo,
        String servico,
        String descricao,
        LocalDate data,
        Long km,
        BigDecimal custo,
        String oficina,
        Long proximaKm,
        LocalDate proximaData
) {
}
