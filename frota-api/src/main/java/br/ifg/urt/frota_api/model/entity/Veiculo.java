package br.ifg.urt.frota_api.model.entity;

import br.ifg.urt.frota_api.model.enums.StatusVeiculo;
import br.ifg.urt.frota_api.model.enums.TipoCombustivel;
import br.ifg.urt.frota_api.model.vo.Placa;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "veiculos")
public class Veiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded // coluna 'placa' na própria tabela veiculos
    private Placa placa;

    @Column(nullable = false, length = 60)
    private String marca;

    @Column(nullable = false, length = 60)
    private String modelo;

    @Column(nullable = false)
    private Integer ano;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoCombustivel combustivel;

    @Column(name = "km_atual", nullable = false)
    private Long kmAtual;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusVeiculo status = StatusVeiculo.ATIVO;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    public Veiculo() {
    }

    @PrePersist
    void prePersist() {
        criadoEm = LocalDateTime.now();
        if (status == null) {
            status = StatusVeiculo.ATIVO;
        }
    }

    /** Regra de negócio: o hodômetro só avança. */
    public void atualizarQuilometragem(Long novoKm) {
        if (novoKm != null && (kmAtual == null || novoKm > kmAtual)) {
            this.kmAtual = novoKm;
        }
    }

    public boolean isAtivo() {
        return status != StatusVeiculo.INATIVO;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Placa getPlaca() { return placa; }
    public void setPlaca(Placa placa) { this.placa = placa; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public Integer getAno() { return ano; }
    public void setAno(Integer ano) { this.ano = ano; }
    public TipoCombustivel getCombustivel() { return combustivel; }
    public void setCombustivel(TipoCombustivel combustivel) { this.combustivel = combustivel; }
    public Long getKmAtual() { return kmAtual; }
    public void setKmAtual(Long kmAtual) { this.kmAtual = kmAtual; }
    public StatusVeiculo getStatus() { return status; }
    public void setStatus(StatusVeiculo status) { this.status = status; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
