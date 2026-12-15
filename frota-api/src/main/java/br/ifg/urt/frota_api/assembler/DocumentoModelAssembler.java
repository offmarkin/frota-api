package br.ifg.urt.frota_api.assembler;

import br.ifg.urt.frota_api.controller.DocumentoController;
import br.ifg.urt.frota_api.controller.MotoristaController;
import br.ifg.urt.frota_api.controller.VeiculoController;
import br.ifg.urt.frota_api.dto.documento.DocumentoResponseDTO;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class DocumentoModelAssembler
        implements RepresentationModelAssembler<DocumentoResponseDTO, EntityModel<DocumentoResponseDTO>> {

    @Override
    public EntityModel<DocumentoResponseDTO> toModel(DocumentoResponseDTO dto) {
        EntityModel<DocumentoResponseDTO> model = EntityModel.of(dto);
        model.add(linkTo(methodOn(DocumentoController.class).buscarPorId(dto.id())).withSelfRel());
        if (dto.veiculoId() != null) {
            model.add(linkTo(methodOn(VeiculoController.class).buscarPorId(dto.veiculoId())).withRel("veiculo"));
        }
        if (dto.motoristaId() != null) {
            model.add(linkTo(methodOn(MotoristaController.class).buscarPorId(dto.motoristaId())).withRel("motorista"));
        }
        return model;
    }
}
