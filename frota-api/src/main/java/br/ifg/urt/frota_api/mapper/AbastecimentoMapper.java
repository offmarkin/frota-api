package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.dto.abastecimento.AbastecimentoRequestDTO;
import br.ifg.urt.frota_api.dto.abastecimento.AbastecimentoResponseDTO;
import br.ifg.urt.frota_api.model.entity.Abastecimento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = ValueObjectMapper.class)
public interface AbastecimentoMapper {

    @Mapping(source = "veiculo.id", target = "veiculoId")
    @Mapping(source = "veiculo.placa", target = "placa")
    @Mapping(source = "motorista.id", target = "motoristaId")
    @Mapping(source = "motorista.nome", target = "motoristaNome")
    AbastecimentoResponseDTO toResponseDTO(Abastecimento abastecimento);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "veiculo", ignore = true)   // o Service busca e associa
    @Mapping(target = "motorista", ignore = true)
    Abastecimento toEntity(AbastecimentoRequestDTO dto);
}
