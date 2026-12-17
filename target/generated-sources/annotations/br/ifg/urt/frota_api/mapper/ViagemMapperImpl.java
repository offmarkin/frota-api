package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.dto.viagem.ViagemResponseDTO;
import br.ifg.urt.frota_api.model.entity.Motorista;
import br.ifg.urt.frota_api.model.entity.Veiculo;
import br.ifg.urt.frota_api.model.entity.Viagem;
import br.ifg.urt.frota_api.model.enums.SituacaoViagem;
import br.ifg.urt.frota_api.model.vo.Placa;
import java.time.LocalDateTime;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-15T19:36:05-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.2 (Oracle Corporation)"
)
@Component
public class ViagemMapperImpl implements ViagemMapper {

    @Autowired
    private ValueObjectMapper valueObjectMapper;

    @Override
    public ViagemResponseDTO toResponseDTO(Viagem viagem) {
        if ( viagem == null ) {
            return null;
        }

        Long veiculoId = null;
        String placa = null;
        String veiculoModelo = null;
        Long motoristaId = null;
        String motoristaNome = null;
        Long id = null;
        LocalDateTime dataHoraRetirada = null;
        Long kmInicial = null;
        String destino = null;
        String finalidade = null;
        LocalDateTime dataHoraDevolucao = null;
        Long kmFinal = null;
        Long kmPercorridos = null;
        SituacaoViagem situacao = null;
        String observacao = null;

        veiculoId = viagemVeiculoId( viagem );
        placa = valueObjectMapper.fromPlaca( viagemVeiculoPlaca( viagem ) );
        veiculoModelo = viagemVeiculoModelo( viagem );
        motoristaId = viagemMotoristaId( viagem );
        motoristaNome = viagemMotoristaNome( viagem );
        id = viagem.getId();
        dataHoraRetirada = viagem.getDataHoraRetirada();
        kmInicial = viagem.getKmInicial();
        destino = viagem.getDestino();
        finalidade = viagem.getFinalidade();
        dataHoraDevolucao = viagem.getDataHoraDevolucao();
        kmFinal = viagem.getKmFinal();
        kmPercorridos = viagem.getKmPercorridos();
        situacao = viagem.getSituacao();
        observacao = viagem.getObservacao();

        ViagemResponseDTO viagemResponseDTO = new ViagemResponseDTO( id, veiculoId, placa, veiculoModelo, motoristaId, motoristaNome, dataHoraRetirada, kmInicial, destino, finalidade, dataHoraDevolucao, kmFinal, kmPercorridos, situacao, observacao );

        return viagemResponseDTO;
    }

    private Long viagemVeiculoId(Viagem viagem) {
        Veiculo veiculo = viagem.getVeiculo();
        if ( veiculo == null ) {
            return null;
        }
        return veiculo.getId();
    }

    private Placa viagemVeiculoPlaca(Viagem viagem) {
        Veiculo veiculo = viagem.getVeiculo();
        if ( veiculo == null ) {
            return null;
        }
        return veiculo.getPlaca();
    }

    private String viagemVeiculoModelo(Viagem viagem) {
        Veiculo veiculo = viagem.getVeiculo();
        if ( veiculo == null ) {
            return null;
        }
        return veiculo.getModelo();
    }

    private Long viagemMotoristaId(Viagem viagem) {
        Motorista motorista = viagem.getMotorista();
        if ( motorista == null ) {
            return null;
        }
        return motorista.getId();
    }

    private String viagemMotoristaNome(Viagem viagem) {
        Motorista motorista = viagem.getMotorista();
        if ( motorista == null ) {
            return null;
        }
        return motorista.getNome();
    }
}
