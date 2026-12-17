package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.dto.veiculo.VeiculoRequestDTO;
import br.ifg.urt.frota_api.dto.veiculo.VeiculoResponseDTO;
import br.ifg.urt.frota_api.model.entity.Veiculo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = ValueObjectMapper.class)
public interface VeiculoMapper {

    VeiculoResponseDTO toResponseDTO(Veiculo veiculo);

    @Mapping(target = "id", ignore = true) // segurança: o cliente não define o ID
    @Mapping(target = "status", ignore = true)
    Veiculo toEntity(VeiculoRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "kmAtual", ignore = true) // km só muda via abastecimento/manutenção ou regra própria
    void updateEntity(VeiculoRequestDTO dto, @MappingTarget Veiculo veiculo);
}
