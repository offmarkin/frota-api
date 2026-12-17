package br.ifg.urt.frota_api.assembler;

import br.ifg.urt.frota_api.controller.DocumentoController;
import br.ifg.urt.frota_api.controller.MotoristaController;
import br.ifg.urt.frota_api.controller.ViagemController;
import br.ifg.urt.frota_api.dto.motorista.MotoristaResponseDTO;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class MotoristaModelAssembler
        implements RepresentationModelAssembler<MotoristaResponseDTO, EntityModel<MotoristaResponseDTO>> {

    @Override
    public EntityModel<MotoristaResponseDTO> toModel(MotoristaResponseDTO dto) {
        EntityModel<MotoristaResponseDTO> model = EntityModel.of(dto);
        model.add(linkTo(methodOn(MotoristaController.class).buscarPorId(dto.id())).withSelfRel());
        model.add(linkTo(methodOn(MotoristaController.class).listar(null, null)).withRel("motoristas"));
        model.add(linkTo(methodOn(DocumentoController.class).listar(null, null, dto.id(), null)).withRel("documentos"));
        model.add(linkTo(methodOn(ViagemController.class).listar(null, dto.id(), null, null)).withRel("viagens"));
        if (dto.ativo()) {
            model.add(linkTo(methodOn(MotoristaController.class).inativar(dto.id())).withRel("inativar"));
        }
        return model;
    }
}
