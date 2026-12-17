package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.dto.manutencao.ManutencaoRequestDTO;
import br.ifg.urt.frota_api.dto.manutencao.ManutencaoResponseDTO;
import br.ifg.urt.frota_api.model.entity.Manutencao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = ValueObjectMapper.class)
public interface ManutencaoMapper {

    @Mapping(source = "veiculo.id", target = "veiculoId")
    @Mapping(source = "veiculo.placa", target = "placa")
    ManutencaoResponseDTO toResponseDTO(Manutencao manutencao);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "veiculo", ignore = true)
    @Mapping(target = "proximaKm", ignore = true)   // calculados por agendarProxima()
    @Mapping(target = "proximaData", ignore = true)
    Manutencao toEntity(ManutencaoRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "veiculo", ignore = true)
    @Mapping(target = "proximaKm", ignore = true)
    @Mapping(target = "proximaData", ignore = true)
    void updateEntity(ManutencaoRequestDTO dto, @MappingTarget Manutencao manutencao);
}
