package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.dto.motorista.MotoristaRequestDTO;
import br.ifg.urt.frota_api.dto.motorista.MotoristaResponseDTO;
import br.ifg.urt.frota_api.model.entity.Motorista;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = ValueObjectMapper.class)
public interface MotoristaMapper {

    MotoristaResponseDTO toResponseDTO(Motorista motorista);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ativo", ignore = true)
    Motorista toEntity(MotoristaRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ativo", ignore = true)
    void updateEntity(MotoristaRequestDTO dto, @MappingTarget Motorista motorista);
}
