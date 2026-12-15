package br.ifg.urt.frota_api.mapper;

import br.ifg.urt.frota_api.dto.documento.DocumentoRequestDTO;
import br.ifg.urt.frota_api.dto.documento.DocumentoResponseDTO;
import br.ifg.urt.frota_api.model.entity.Documento;
import br.ifg.urt.frota_api.model.entity.Motorista;
import br.ifg.urt.frota_api.model.entity.Veiculo;
import br.ifg.urt.frota_api.model.enums.SituacaoVencimento;
import br.ifg.urt.frota_api.model.enums.TipoDocumento;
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
public class DocumentoMapperImpl implements DocumentoMapper {

    @Autowired
    private ValueObjectMapper valueObjectMapper;

    @Override
    public DocumentoResponseDTO toResponseDTO(Documento documento) {
        if ( documento == null ) {
            return null;
        }

        Long veiculoId = null;
        String placa = null;
        Long motoristaId = null;
        String motoristaNome = null;
        Long id = null;
        TipoDocumento tipo = null;
        String numero = null;
        LocalDate dataEmissao = null;
        LocalDate dataVencimento = null;
        BigDecimal valor = null;
        String observacao = null;

        veiculoId = documentoVeiculoId( documento );
        placa = valueObjectMapper.fromPlaca( documentoVeiculoPlaca( documento ) );
        motoristaId = documentoMotoristaId( documento );
        motoristaNome = documentoMotoristaNome( documento );
        id = documento.getId();
        tipo = documento.getTipo();
        numero = documento.getNumero();
        dataEmissao = documento.getDataEmissao();
        dataVencimento = documento.getDataVencimento();
        valor = documento.getValor();
        observacao = documento.getObservacao();

        Long diasParaVencer = documento.diasParaVencer(java.time.LocalDate.now());
        SituacaoVencimento situacao = documento.situacao(java.time.LocalDate.now(), DIAS_ANTECEDENCIA_PADRAO);

        DocumentoResponseDTO documentoResponseDTO = new DocumentoResponseDTO( id, tipo, numero, dataEmissao, dataVencimento, valor, veiculoId, placa, motoristaId, motoristaNome, observacao, diasParaVencer, situacao );

        return documentoResponseDTO;
    }

    @Override
    public Documento toEntity(DocumentoRequestDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Documento documento = new Documento();

        documento.setTipo( dto.tipo() );
        documento.setNumero( dto.numero() );
        documento.setDataEmissao( dto.dataEmissao() );
        documento.setDataVencimento( dto.dataVencimento() );
        documento.setValor( dto.valor() );
        documento.setObservacao( dto.observacao() );

        return documento;
    }

    @Override
    public void updateEntity(DocumentoRequestDTO dto, Documento documento) {
        if ( dto == null ) {
            return;
        }

        documento.setTipo( dto.tipo() );
        documento.setNumero( dto.numero() );
        documento.setDataEmissao( dto.dataEmissao() );
        documento.setDataVencimento( dto.dataVencimento() );
        documento.setValor( dto.valor() );
        documento.setObservacao( dto.observacao() );
    }

    private Long documentoVeiculoId(Documento documento) {
        Veiculo veiculo = documento.getVeiculo();
        if ( veiculo == null ) {
            return null;
        }
        return veiculo.getId();
    }

    private Placa documentoVeiculoPlaca(Documento documento) {
        Veiculo veiculo = documento.getVeiculo();
        if ( veiculo == null ) {
            return null;
        }
        return veiculo.getPlaca();
    }

    private Long documentoMotoristaId(Documento documento) {
        Motorista motorista = documento.getMotorista();
        if ( motorista == null ) {
            return null;
        }
        return motorista.getId();
    }

    private String documentoMotoristaNome(Documento documento) {
        Motorista motorista = documento.getMotorista();
        if ( motorista == null ) {
            return null;
        }
        return motorista.getNome();
    }
}
