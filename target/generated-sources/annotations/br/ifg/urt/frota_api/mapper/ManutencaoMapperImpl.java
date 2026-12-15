package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.dto.manutencao.ManutencaoRequestDTO;
import br.ifg.urt.frota_api.dto.manutencao.ManutencaoResponseDTO;
import br.ifg.urt.frota_api.model.entity.Manutencao;
import br.ifg.urt.frota_api.model.entity.Veiculo;
import br.ifg.urt.frota_api.model.enums.TipoManutencao;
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
public class ManutencaoMapperImpl implements ManutencaoMapper {

    @Autowired
    private ValueObjectMapper valueObjectMapper;

    @Override
    public ManutencaoResponseDTO toResponseDTO(Manutencao manutencao) {
        if ( manutencao == null ) {
            return null;
        }

        Long veiculoId = null;
        String placa = null;
        Long id = null;
        TipoManutencao tipo = null;
        String servico = null;
        String descricao = null;
        LocalDate data = null;
        Long km = null;
        BigDecimal custo = null;
        String oficina = null;
        Long proximaKm = null;
        LocalDate proximaData = null;

        veiculoId = manutencaoVeiculoId( manutencao );
        placa = valueObjectMapper.fromPlaca( manutencaoVeiculoPlaca( manutencao ) );
        id = manutencao.getId();
        tipo = manutencao.getTipo();
        servico = manutencao.getServico();
        descricao = manutencao.getDescricao();
        data = manutencao.getData();
        km = manutencao.getKm();
        custo = manutencao.getCusto();
        oficina = manutencao.getOficina();
        proximaKm = manutencao.getProximaKm();
        proximaData = manutencao.getProximaData();

        ManutencaoResponseDTO manutencaoResponseDTO = new ManutencaoResponseDTO( id, veiculoId, placa, tipo, servico, descricao, data, km, custo, oficina, proximaKm, proximaData );

        return manutencaoResponseDTO;
    }

    @Override
    public Manutencao toEntity(ManutencaoRequestDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Manutencao manutencao = new Manutencao();

        manutencao.setTipo( dto.tipo() );
        manutencao.setServico( dto.servico() );
        manutencao.setDescricao( dto.descricao() );
        manutencao.setData( dto.data() );
        manutencao.setKm( dto.km() );
        manutencao.setCusto( dto.custo() );
        manutencao.setOficina( dto.oficina() );

        return manutencao;
    }

    @Override
    public void updateEntity(ManutencaoRequestDTO dto, Manutencao manutencao) {
        if ( dto == null ) {
            return;
        }

        manutencao.setTipo( dto.tipo() );
        manutencao.setServico( dto.servico() );
        manutencao.setDescricao( dto.descricao() );
        manutencao.setData( dto.data() );
        manutencao.setKm( dto.km() );
        manutencao.setCusto( dto.custo() );
        manutencao.setOficina( dto.oficina() );
    }

    private Long manutencaoVeiculoId(Manutencao manutencao) {
        Veiculo veiculo = manutencao.getVeiculo();
        if ( veiculo == null ) {
            return null;
        }
        return veiculo.getId();
    }

    private Placa manutencaoVeiculoPlaca(Manutencao manutencao) {
        Veiculo veiculo = manutencao.getVeiculo();
        if ( veiculo == null ) {
            return null;
        }
        return veiculo.getPlaca();
    }
}
