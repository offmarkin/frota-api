package br.ifg.urt.frota_api.assembler;

import br.ifg.urt.frota_api.controller.AbastecimentoController;
import br.ifg.urt.frota_api.controller.MotoristaController;
import br.ifg.urt.frota_api.controller.VeiculoController;
import br.ifg.urt.frota_api.dto.abastecimento.AbastecimentoResponseDTO;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class AbastecimentoModelAssembler
        implements RepresentationModelAssembler<AbastecimentoResponseDTO, EntityModel<AbastecimentoResponseDTO>> {

    @Override
    public EntityModel<AbastecimentoResponseDTO> toModel(AbastecimentoResponseDTO dto) {
        EntityModel<AbastecimentoResponseDTO> model = EntityModel.of(dto);
        model.add(linkTo(methodOn(AbastecimentoController.class).buscarPorId(dto.id())).withSelfRel());
        model.add(linkTo(methodOn(VeiculoController.class).buscarPorId(dto.veiculoId())).withRel("veiculo"));
        if (dto.motoristaId() != null) {
            model.add(linkTo(methodOn(MotoristaController.class).buscarPorId(dto.motoristaId())).withRel("motorista"));
        }
        return model;
    }
}
