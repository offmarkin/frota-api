package br.ifg.urt.frota_api.dto.veiculo;

import br.ifg.urt.frota_api.model.enums.StatusVeiculo;
import br.ifg.urt.frota_api.model.enums.TipoCombustivel;
import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "veiculos")
public record VeiculoResponseDTO(
        Long id,
        String placa,
        String marca,
        String modelo,
        Integer ano,
        TipoCombustivel combustivel,
        Long kmAtual,
        StatusVeiculo status
) {
}
