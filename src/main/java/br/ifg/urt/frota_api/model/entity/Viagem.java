package br.ifg.urt.frota_api.model.entity;

import br.ifg.urt.frota_api.exception.RegraNegocioException;
import br.ifg.urt.frota_api.model.enums.SituacaoViagem;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Uso de um veículo: quem retirou, quando, com quantos km, e quando devolveu. */
@Entity
@Table(name = "viagens", indexes = {
        @Index(name = "idx_viagem_veiculo", columnList = "veiculo_id, data_hora_devolucao"),
        @Index(name = "idx_viagem_motorista", columnList = "motorista_id, data_hora_devolucao")
})
public class Viagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "motorista_id", nullable = false)
    private Motorista motorista;

    @Column(name = "data_hora_retirada", nullable = false)
    private LocalDateTime dataHoraRetirada;

    @Column(name = "km_inicial", nullable = false)
    private Long kmInicial;

    @Column(length = 120)
    private String destino;

    @Column(length = 255)
    private String finalidade;

    /** Nulo enquanto a viagem está em andamento. */
    @Column(name = "data_hora_devolucao")
    private LocalDateTime dataHoraDevolucao;

    @Column(name = "km_final")
    private Long kmFinal;

    @Column(length = 500)
    private String observacao;

    public Viagem() {
    }

    public boolean isEmAndamento() {
        return dataHoraDevolucao == null;
    }

    public SituacaoViagem getSituacao() {
        return isEmAndamento() ? SituacaoViagem.EM_ANDAMENTO : SituacaoViagem.FINALIZADA;
    }

    public Long getKmPercorridos() {
        return kmFinal == null ? null : kmFinal - kmInicial;
    }

    /** Regra de negócio da devolução: fica na entidade, como nas aulas (lógica que só depende dela). */
    public void devolver(LocalDateTime dataHora, Long kmFinal, String observacao) {
        if (!isEmAndamento()) {
            throw new RegraNegocioException("Esta viagem já foi finalizada");
        }
        if (dataHora.isBefore(dataHoraRetirada)) {
            throw new RegraNegocioException("A devolução não pode ser antes da retirada");
        }
        if (kmFinal < kmInicial) {
            throw new RegraNegocioException("O km final (" + kmFinal + ") não pode ser menor que o inicial (" + kmInicial + ")");
        }
        this.dataHoraDevolucao = dataHora;
        this.kmFinal = kmFinal;
        if (observacao != null) {
            this.observacao = observacao;
        }
        veiculo.atualizarQuilometragem(kmFinal);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Veiculo getVeiculo() { return veiculo; }
    public void setVeiculo(Veiculo veiculo) { this.veiculo = veiculo; }
    public Motorista getMotorista() { return motorista; }
    public void setMotorista(Motorista motorista) { this.motorista = motorista; }
    public LocalDateTime getDataHoraRetirada() { return dataHoraRetirada; }
    public void setDataHoraRetirada(LocalDateTime dataHoraRetirada) { this.dataHoraRetirada = dataHoraRetirada; }
    public Long getKmInicial() { return kmInicial; }
    public void setKmInicial(Long kmInicial) { this.kmInicial = kmInicial; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public String getFinalidade() { return finalidade; }
    public void setFinalidade(String finalidade) { this.finalidade = finalidade; }
    public LocalDateTime getDataHoraDevolucao() { return dataHoraDevolucao; }
    public Long getKmFinal() { return kmFinal; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
