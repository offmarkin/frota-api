package br.ifg.urt.frota_api.dto.motorista;

import br.ifg.urt.frota_api.model.enums.CategoriaCnh;
import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "motoristas")
public record MotoristaResponseDTO(
        Long id,
        String nome,
        String cpf,
        String cnhNumero,
        CategoriaCnh cnhCategoria,
        String telefone,
        String email,
        boolean ativo
) {
}
