package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.dto.viagem.ViagemResponseDTO;
import br.ifg.urt.frota_api.model.entity.Viagem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = ValueObjectMapper.class)
public interface ViagemMapper {

    @Mapping(source = "veiculo.id", target = "veiculoId")
    @Mapping(source = "veiculo.placa", target = "placa")
    @Mapping(source = "veiculo.modelo", target = "veiculoModelo")
    @Mapping(source = "motorista.id", target = "motoristaId")
    @Mapping(source = "motorista.nome", target = "motoristaNome")
    ViagemResponseDTO toResponseDTO(Viagem viagem); // kmPercorridos e situacao vêm dos getters da entidade
}
