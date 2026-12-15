package br.ifg.urt.frota_api.assembler;

import br.ifg.urt.frota_api.controller.MotoristaController;
import br.ifg.urt.frota_api.controller.VeiculoController;
import br.ifg.urt.frota_api.controller.ViagemController;
import br.ifg.urt.frota_api.dto.viagem.ViagemResponseDTO;
import br.ifg.urt.frota_api.model.enums.SituacaoViagem;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ViagemModelAssembler
        implements RepresentationModelAssembler<ViagemResponseDTO, EntityModel<ViagemResponseDTO>> {

    @Override
    public EntityModel<ViagemResponseDTO> toModel(ViagemResponseDTO dto) {
        EntityModel<ViagemResponseDTO> model = EntityModel.of(dto);
        model.add(linkTo(methodOn(ViagemController.class).buscarPorId(dto.id())).withSelfRel());
        model.add(linkTo(methodOn(VeiculoController.class).buscarPorId(dto.veiculoId())).withRel("veiculo"));
        model.add(linkTo(methodOn(MotoristaController.class).buscarPorId(dto.motoristaId())).withRel("motorista"));
        // Só oferece "devolver" e "cancelar" enquanto a viagem está aberta
        if (dto.situacao() == SituacaoViagem.EM_ANDAMENTO) {
            model.add(linkTo(methodOn(ViagemController.class).devolver(dto.id(), null)).withRel("devolver"));
            model.add(linkTo(methodOn(ViagemController.class).cancelar(dto.id())).withRel("cancelar"));
        }
        return model;
    }
}
