package br.ifg.urt.frota_api.assembler;

import br.ifg.urt.frota_api.controller.*;
import br.ifg.urt.frota_api.dto.veiculo.VeiculoResponseDTO;
import br.ifg.urt.frota_api.model.enums.StatusVeiculo;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class VeiculoModelAssembler
        implements RepresentationModelAssembler<VeiculoResponseDTO, EntityModel<VeiculoResponseDTO>> {

    @Override
    public EntityModel<VeiculoResponseDTO> toModel(VeiculoResponseDTO dto) {
        EntityModel<VeiculoResponseDTO> model = EntityModel.of(dto);
        model.add(linkTo(methodOn(VeiculoController.class).buscarPorId(dto.id())).withSelfRel());
        model.add(linkTo(methodOn(VeiculoController.class).listar(null, null)).withRel("veiculos"));
        model.add(linkTo(methodOn(AbastecimentoController.class).listar(dto.id(), null)).withRel("abastecimentos"));
        model.add(linkTo(methodOn(ManutencaoController.class).listar(dto.id(), null)).withRel("manutencoes"));
        model.add(linkTo(methodOn(ViagemController.class).listar(dto.id(), null, null, null)).withRel("viagens"));
        model.add(linkTo(methodOn(DocumentoController.class).listar(null, dto.id(), null, null)).withRel("documentos"));
        // Links condicionais: o front só mostra a ação se ela for possível
        if (dto.status() != StatusVeiculo.INATIVO) {
            model.add(linkTo(methodOn(VeiculoController.class).atualizar(dto.id(), null)).withRel("atualizar"));
            model.add(linkTo(methodOn(VeiculoController.class).inativar(dto.id())).withRel("inativar"));
        }
        return model;
    }
}
