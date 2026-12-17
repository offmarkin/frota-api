package br.ifg.urt.frota_api.assembler;

import br.ifg.urt.frota_api.controller.ManutencaoController;
import br.ifg.urt.frota_api.controller.VeiculoController;
import br.ifg.urt.frota_api.dto.manutencao.ManutencaoResponseDTO;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ManutencaoModelAssembler
        implements RepresentationModelAssembler<ManutencaoResponseDTO, EntityModel<ManutencaoResponseDTO>> {

    @Override
    public EntityModel<ManutencaoResponseDTO> toModel(ManutencaoResponseDTO dto) {
        EntityModel<ManutencaoResponseDTO> model = EntityModel.of(dto);
        model.add(linkTo(methodOn(ManutencaoController.class).buscarPorId(dto.id())).withSelfRel());
        model.add(linkTo(methodOn(VeiculoController.class).buscarPorId(dto.veiculoId())).withRel("veiculo"));
        model.add(linkTo(methodOn(ManutencaoController.class).alertas(null, null)).withRel("alertas"));
        return model;
    }
}
