package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.model.vo.Cpf;
import br.ifg.urt.frota_api.model.vo.Placa;
import org.mapstruct.Mapper;

/** Ensina o MapStruct a converter String <-> Value Objects. Reutilizado pelos outros mappers. */
@Mapper(componentModel = "spring")
public interface ValueObjectMapper {

    default Placa toPlaca(String valor) {
        return valor == null ? null : new Placa(valor);
    }

    default String fromPlaca(Placa placa) {
        return placa == null ? null : placa.formatada();
    }

    default Cpf toCpf(String valor) {
        return valor == null ? null : new Cpf(valor);
    }

    default String fromCpf(Cpf cpf) {
        return cpf == null ? null : cpf.formatado();
    }
}
