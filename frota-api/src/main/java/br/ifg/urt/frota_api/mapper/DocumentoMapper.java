package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.dto.documento.DocumentoRequestDTO;
import br.ifg.urt.frota_api.dto.documento.DocumentoResponseDTO;
import br.ifg.urt.frota_api.model.entity.Documento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = ValueObjectMapper.class)
public interface DocumentoMapper {

    int DIAS_ANTECEDENCIA_PADRAO = 30;

    @Mapping(source = "veiculo.id", target = "veiculoId")
    @Mapping(source = "veiculo.placa", target = "placa")
    @Mapping(source = "motorista.id", target = "motoristaId")
    @Mapping(source = "motorista.nome", target = "motoristaNome")
    @Mapping(target = "diasParaVencer", expression = "java(documento.diasParaVencer(java.time.LocalDate.now()))")
    @Mapping(target = "situacao", expression = "java(documento.situacao(java.time.LocalDate.now(), DIAS_ANTECEDENCIA_PADRAO))")
    DocumentoResponseDTO toResponseDTO(Documento documento);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "veiculo", ignore = true)
    @Mapping(target = "motorista", ignore = true)
    Documento toEntity(DocumentoRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "veiculo", ignore = true)
    @Mapping(target = "motorista", ignore = true)
    void updateEntity(DocumentoRequestDTO dto, @MappingTarget Documento documento);
}
