package br.ifg.urt.frota_api.dto.viagem;

import br.ifg.urt.frota_api.model.enums.SituacaoViagem;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

@Relation(collectionRelation = "viagens")
public record ViagemResponseDTO(
        Long id,
        Long veiculoId,
        String placa,
        String veiculoModelo,
        Long motoristaId,
        String motoristaNome,
        LocalDateTime dataHoraRetirada,
        Long kmInicial,
        String destino,
        String finalidade,
        LocalDateTime dataHoraDevolucao,
        Long kmFinal,
        Long kmPercorridos,
        SituacaoViagem situacao,
        String observacao
) {
}
