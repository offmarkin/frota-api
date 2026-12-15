package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.dto.veiculo.VeiculoRequestDTO;
import br.ifg.urt.frota_api.dto.veiculo.VeiculoResponseDTO;
import br.ifg.urt.frota_api.model.entity.Veiculo;
import br.ifg.urt.frota_api.model.enums.StatusVeiculo;
import br.ifg.urt.frota_api.model.enums.TipoCombustivel;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-15T19:36:05-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.2 (Oracle Corporation)"
)
@Component
public class VeiculoMapperImpl implements VeiculoMapper {

    @Autowired
    private ValueObjectMapper valueObjectMapper;

    @Override
    public VeiculoResponseDTO toResponseDTO(Veiculo veiculo) {
        if ( veiculo == null ) {
            return null;
        }

        Long id = null;
        String placa = null;
        String marca = null;
        String modelo = null;
        Integer ano = null;
        TipoCombustivel combustivel = null;
        Long kmAtual = null;
        StatusVeiculo status = null;

        id = veiculo.getId();
        placa = valueObjectMapper.fromPlaca( veiculo.getPlaca() );
        marca = veiculo.getMarca();
        modelo = veiculo.getModelo();
        ano = veiculo.getAno();
        combustivel = veiculo.getCombustivel();
        kmAtual = veiculo.getKmAtual();
        status = veiculo.getStatus();

        VeiculoResponseDTO veiculoResponseDTO = new VeiculoResponseDTO( id, placa, marca, modelo, ano, combustivel, kmAtual, status );

        return veiculoResponseDTO;
    }

    @Override
    public Veiculo toEntity(VeiculoRequestDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Veiculo veiculo = new Veiculo();

        veiculo.setPlaca( valueObjectMapper.toPlaca( dto.placa() ) );
        veiculo.setMarca( dto.marca() );
        veiculo.setModelo( dto.modelo() );
        veiculo.setAno( dto.ano() );
        veiculo.setCombustivel( dto.combustivel() );
        veiculo.setKmAtual( dto.kmAtual() );

        return veiculo;
    }

    @Override
    public void updateEntity(VeiculoRequestDTO dto, Veiculo veiculo) {
        if ( dto == null ) {
            return;
        }

        veiculo.setPlaca( valueObjectMapper.toPlaca( dto.placa() ) );
        veiculo.setMarca( dto.marca() );
        veiculo.setModelo( dto.modelo() );
        veiculo.setAno( dto.ano() );
        veiculo.setCombustivel( dto.combustivel() );
    }
}
