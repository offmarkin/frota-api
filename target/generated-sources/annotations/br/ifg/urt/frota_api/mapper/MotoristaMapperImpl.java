package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.dto.motorista.MotoristaRequestDTO;
import br.ifg.urt.frota_api.dto.motorista.MotoristaResponseDTO;
import br.ifg.urt.frota_api.model.entity.Motorista;
import br.ifg.urt.frota_api.model.enums.CategoriaCnh;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-15T09:52:22-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.2 (Oracle Corporation)"
)
@Component
public class MotoristaMapperImpl implements MotoristaMapper {

    @Autowired
    private ValueObjectMapper valueObjectMapper;

    @Override
    public MotoristaResponseDTO toResponseDTO(Motorista motorista) {
        if ( motorista == null ) {
            return null;
        }

        Long id = null;
        String nome = null;
        String cpf = null;
        String cnhNumero = null;
        CategoriaCnh cnhCategoria = null;
        String telefone = null;
        String email = null;
        boolean ativo = false;

        id = motorista.getId();
        nome = motorista.getNome();
        cpf = valueObjectMapper.fromCpf( motorista.getCpf() );
        cnhNumero = motorista.getCnhNumero();
        cnhCategoria = motorista.getCnhCategoria();
        telefone = motorista.getTelefone();
        email = motorista.getEmail();
        ativo = motorista.isAtivo();

        MotoristaResponseDTO motoristaResponseDTO = new MotoristaResponseDTO( id, nome, cpf, cnhNumero, cnhCategoria, telefone, email, ativo );

        return motoristaResponseDTO;
    }

    @Override
    public Motorista toEntity(MotoristaRequestDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Motorista motorista = new Motorista();

        motorista.setNome( dto.nome() );
        motorista.setCpf( valueObjectMapper.toCpf( dto.cpf() ) );
        motorista.setCnhNumero( dto.cnhNumero() );
        motorista.setCnhCategoria( dto.cnhCategoria() );
        motorista.setTelefone( dto.telefone() );
        motorista.setEmail( dto.email() );

        return motorista;
    }

    @Override
    public void updateEntity(MotoristaRequestDTO dto, Motorista motorista) {
        if ( dto == null ) {
            return;
        }

        motorista.setNome( dto.nome() );
        motorista.setCpf( valueObjectMapper.toCpf( dto.cpf() ) );
        motorista.setCnhNumero( dto.cnhNumero() );
        motorista.setCnhCategoria( dto.cnhCategoria() );
        motorista.setTelefone( dto.telefone() );
        motorista.setEmail( dto.email() );
    }
}
