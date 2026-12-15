package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.dto.abastecimento.AbastecimentoRequestDTO;
import br.ifg.urt.frota_api.dto.abastecimento.AbastecimentoResponseDTO;
import br.ifg.urt.frota_api.model.entity.Abastecimento;
import br.ifg.urt.frota_api.model.entity.Motorista;
import br.ifg.urt.frota_api.model.entity.Veiculo;
import br.ifg.urt.frota_api.model.enums.TipoCombustivel;
import br.ifg.urt.frota_api.model.vo.Placa;
import java.math.BigDecimal;
import java.time.LocalDate;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-15T09:52:22-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.2 (Oracle Corporation)"
)
@Component
public class AbastecimentoMapperImpl implements AbastecimentoMapper {

    @Autowired
    private ValueObjectMapper valueObjectMapper;

    @Override
    public AbastecimentoResponseDTO toResponseDTO(Abastecimento abastecimento) {
        if ( abastecimento == null ) {
            return null;
        }

        Long veiculoId = null;
        String placa = null;
        Long motoristaId = null;
        String motoristaNome = null;
        Long id = null;
        LocalDate data = null;
        Long km = null;
        BigDecimal litros = null;
        BigDecimal valorTotal = null;
        BigDecimal precoPorLitro = null;
        TipoCombustivel combustivel = null;
        boolean tanqueCheio = false;
        String posto = null;
        Long kmPercorridos = null;
        BigDecimal consumoKmL = null;

        veiculoId = abastecimentoVeiculoId( abastecimento );
        placa = valueObjectMapper.fromPlaca( abastecimentoVeiculoPlaca( abastecimento ) );
        motoristaId = abastecimentoMotoristaId( abastecimento );
        motoristaNome = abastecimentoMotoristaNome( abastecimento );
        id = abastecimento.getId();
        data = abastecimento.getData();
        km = abastecimento.getKm();
        litros = abastecimento.getLitros();
        valorTotal = abastecimento.getValorTotal();
        precoPorLitro = abastecimento.getPrecoPorLitro();
        combustivel = abastecimento.getCombustivel();
        tanqueCheio = abastecimento.isTanqueCheio();
        posto = abastecimento.getPosto();
        kmPercorridos = abastecimento.getKmPercorridos();
        consumoKmL = abastecimento.getConsumoKmL();

        AbastecimentoResponseDTO abastecimentoResponseDTO = new AbastecimentoResponseDTO( id, veiculoId, placa, motoristaId, motoristaNome, data, km, litros, valorTotal, precoPorLitro, combustivel, tanqueCheio, posto, kmPercorridos, consumoKmL );

        return abastecimentoResponseDTO;
    }

    @Override
    public Abastecimento toEntity(AbastecimentoRequestDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Abastecimento abastecimento = new Abastecimento();

        abastecimento.setData( dto.data() );
        abastecimento.setKm( dto.km() );
        abastecimento.setLitros( dto.litros() );
        abastecimento.setValorTotal( dto.valorTotal() );
        abastecimento.setCombustivel( dto.combustivel() );
        if ( dto.tanqueCheio() != null ) {
            abastecimento.setTanqueCheio( dto.tanqueCheio() );
        }
        abastecimento.setPosto( dto.posto() );

        return abastecimento;
    }

    private Long abastecimentoVeiculoId(Abastecimento abastecimento) {
        Veiculo veiculo = abastecimento.getVeiculo();
        if ( veiculo == null ) {
            return null;
        }
        return veiculo.getId();
    }

    private Placa abastecimentoVeiculoPlaca(Abastecimento abastecimento) {
        Veiculo veiculo = abastecimento.getVeiculo();
        if ( veiculo == null ) {
            return null;
        }
        return veiculo.getPlaca();
    }

    private Long abastecimentoMotoristaId(Abastecimento abastecimento) {
        Motorista motorista = abastecimento.getMotorista();
        if ( motorista == null ) {
            return null;
        }
        return motorista.getId();
    }

    private String abastecimentoMotoristaNome(Abastecimento abastecimento) {
        Motorista motorista = abastecimento.getMotorista();
        if ( motorista == null ) {
            return null;
        }
        return motorista.getNome();
    }
}
