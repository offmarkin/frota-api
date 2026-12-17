package br.ifg.urt.frota_api.model.entity;

import br.ifg.urt.frota_api.model.enums.TipoManutencao;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "manutencoes", indexes = @Index(name = "idx_manut_veiculo_servico", columnList = "veiculo_id, servico"))
public class Manutencao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoManutencao tipo;

    /** Ex.: "Troca de óleo", "Pneus", "Freios". Usado para agrupar os alertas. */
    @Column(nullable = false, length = 80)
    private String servico;

    @Column(length = 500)
    private String descricao;

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false)
    private Long km;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal custo;

    @Column(length = 120)
    private String oficina;

    /** Próxima revisão (o que vier primeiro: km ou data). */
    @Column(name = "proxima_km")
    private Long proximaKm;

    @Column(name = "proxima_data")
    private LocalDate proximaData;

    public Manutencao() {
    }

    /** Calcula a próxima revisão a partir dos intervalos informados ("a cada X km ou Y meses"). */
    public void agendarProxima(Long intervaloKm, Integer intervaloMeses) {
        this.proximaKm = intervaloKm != null ? km + intervaloKm : null;
        this.proximaData = intervaloMeses != null ? data.plusMonths(intervaloMeses) : null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Veiculo getVeiculo() { return veiculo; }
    public void setVeiculo(Veiculo veiculo) { this.veiculo = veiculo; }
    public TipoManutencao getTipo() { return tipo; }
    public void setTipo(TipoManutencao tipo) { this.tipo = tipo; }
    public String getServico() { return servico; }
    public void setServico(String servico) { this.servico = servico; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public Long getKm() { return km; }
    public void setKm(Long km) { this.km = km; }
    public BigDecimal getCusto() { return custo; }
    public void setCusto(BigDecimal custo) { this.custo = custo; }
    public String getOficina() { return oficina; }
    public void setOficina(String oficina) { this.oficina = oficina; }
    public Long getProximaKm() { return proximaKm; }
    public void setProximaKm(Long proximaKm) { this.proximaKm = proximaKm; }
    public LocalDate getProximaData() { return proximaData; }
    public void setProximaData(LocalDate proximaData) { this.proximaData = proximaData; }
}
