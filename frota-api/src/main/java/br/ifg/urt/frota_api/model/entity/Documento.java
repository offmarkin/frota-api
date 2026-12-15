package br.ifg.urt.frota_api.model.entity;

import br.ifg.urt.frota_api.model.enums.SituacaoVencimento;
import br.ifg.urt.frota_api.model.enums.TipoDocumento;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "documentos", indexes = @Index(name = "idx_doc_vencimento", columnList = "data_vencimento"))
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoDocumento tipo;

    @Column(length = 60)
    private String numero;

    @Column(name = "data_emissao", nullable = false)
    private LocalDate dataEmissao;

    @Column(name = "data_vencimento", nullable = false)
    private LocalDate dataVencimento;

    /** Custo do documento (seguro, licenciamento, IPVA...). Entra no dashboard de custos. */
    @Column(precision = 12, scale = 2)
    private BigDecimal valor;

    /** CNH pertence a um motorista; os demais documentos pertencem a um veículo. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "veiculo_id")
    private Veiculo veiculo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "motorista_id")
    private Motorista motorista;

    @Column(length = 500)
    private String observacao;

    public Documento() {
    }

    public long diasParaVencer(LocalDate hoje) {
        return ChronoUnit.DAYS.between(hoje, dataVencimento);
    }

    public SituacaoVencimento situacao(LocalDate hoje, int diasAntecedencia) {
        long dias = diasParaVencer(hoje);
        if (dias < 0) {
            return SituacaoVencimento.VENCIDO;
        }
        return dias <= diasAntecedencia ? SituacaoVencimento.A_VENCER : SituacaoVencimento.EM_DIA;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TipoDocumento getTipo() { return tipo; }
    public void setTipo(TipoDocumento tipo) { this.tipo = tipo; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public LocalDate getDataEmissao() { return dataEmissao; }
    public void setDataEmissao(LocalDate dataEmissao) { this.dataEmissao = dataEmissao; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public void setDataVencimento(LocalDate dataVencimento) { this.dataVencimento = dataVencimento; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public Veiculo getVeiculo() { return veiculo; }
    public void setVeiculo(Veiculo veiculo) { this.veiculo = veiculo; }
    public Motorista getMotorista() { return motorista; }
    public void setMotorista(Motorista motorista) { this.motorista = motorista; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
