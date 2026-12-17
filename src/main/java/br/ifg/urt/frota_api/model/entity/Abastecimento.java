package br.ifg.urt.frota_api.model.entity;

import br.ifg.urt.frota_api.model.enums.TipoCombustivel;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "abastecimentos", indexes = @Index(name = "idx_abast_veiculo_km", columnList = "veiculo_id, km"))
public class Abastecimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "motorista_id")
    private Motorista motorista;

    @Column(nullable = false)
    private LocalDate data;

    /** Leitura do hodômetro no momento do abastecimento. */
    @Column(nullable = false)
    private Long km;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal litros;

    @Column(name = "valor_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoCombustivel combustivel;

    @Column(name = "tanque_cheio", nullable = false)
    private boolean tanqueCheio;

    @Column(length = 120)
    private String posto;

    /** Preenchidos apenas quando é possível calcular o consumo (tanque cheio a tanque cheio). */
    @Column(name = "km_percorridos")
    private Long kmPercorridos;

    @Column(name = "litros_consumidos", precision = 10, scale = 3)
    private BigDecimal litrosConsumidos;

    @Column(name = "consumo_km_l", precision = 8, scale = 2)
    private BigDecimal consumoKmL;

    public Abastecimento() {
    }

    /**
     * Método do tanque cheio: km rodados desde o último tanque cheio divididos pelos litros
     * colocados desde então (parciais + este).
     */
    public void registrarConsumo(long kmPercorridos, BigDecimal litrosConsumidos) {
        if (kmPercorridos <= 0 || litrosConsumidos == null || litrosConsumidos.signum() <= 0) {
            return;
        }
        this.kmPercorridos = kmPercorridos;
        this.litrosConsumidos = litrosConsumidos;
        this.consumoKmL = BigDecimal.valueOf(kmPercorridos).divide(litrosConsumidos, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getPrecoPorLitro() {
        if (litros == null || litros.signum() == 0 || valorTotal == null) {
            return null;
        }
        return valorTotal.divide(litros, 3, RoundingMode.HALF_UP);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Veiculo getVeiculo() { return veiculo; }
    public void setVeiculo(Veiculo veiculo) { this.veiculo = veiculo; }
    public Motorista getMotorista() { return motorista; }
    public void setMotorista(Motorista motorista) { this.motorista = motorista; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public Long getKm() { return km; }
    public void setKm(Long km) { this.km = km; }
    public BigDecimal getLitros() { return litros; }
    public void setLitros(BigDecimal litros) { this.litros = litros; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public TipoCombustivel getCombustivel() { return combustivel; }
    public void setCombustivel(TipoCombustivel combustivel) { this.combustivel = combustivel; }
    public boolean isTanqueCheio() { return tanqueCheio; }
    public void setTanqueCheio(boolean tanqueCheio) { this.tanqueCheio = tanqueCheio; }
    public String getPosto() { return posto; }
    public void setPosto(String posto) { this.posto = posto; }
    public Long getKmPercorridos() { return kmPercorridos; }
    public BigDecimal getLitrosConsumidos() { return litrosConsumidos; }
    public BigDecimal getConsumoKmL() { return consumoKmL; }
}
