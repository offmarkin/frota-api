package br.ifg.urt.frota_api.dto.documento;

import br.ifg.urt.frota_api.model.enums.SituacaoVencimento;
import br.ifg.urt.frota_api.model.enums.TipoDocumento;
import org.springframework.hateoas.server.core.Relation;

import java.math.BigDecimal;
import java.time.LocalDate;

@Relation(collectionRelation = "documentos")
public record DocumentoResponseDTO(
        Long id,
        TipoDocumento tipo,
        String numero,
        LocalDate dataEmissao,
        LocalDate dataVencimento,
        BigDecimal valor,
        Long veiculoId,
        String placa,
        Long motoristaId,
        String motoristaNome,
        String observacao,
        Long diasParaVencer,
        SituacaoVencimento situacao
) {
}
