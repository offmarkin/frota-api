package br.ifg.urt.frota_api.dto.abastecimento;

import br.ifg.urt.frota_api.model.enums.TipoCombustivel;
import org.springframework.hateoas.server.core.Relation;

import java.math.BigDecimal;
import java.time.LocalDate;

@Relation(collectionRelation = "abastecimentos")
public record AbastecimentoResponseDTO(
        Long id,
        Long veiculoId,
        String placa,
        Long motoristaId,
        String motoristaNome,
        LocalDate data,
        Long km,
        BigDecimal litros,
        BigDecimal valorTotal,
        BigDecimal precoPorLitro,
        TipoCombustivel combustivel,
        boolean tanqueCheio,
        String posto,
        Long kmPercorridos,
        BigDecimal consumoKmL
) {
}
