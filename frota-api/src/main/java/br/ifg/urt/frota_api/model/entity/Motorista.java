package br.ifg.urt.frota_api.model.entity;

import br.ifg.urt.frota_api.model.enums.CategoriaCnh;
import br.ifg.urt.frota_api.model.vo.Cpf;
import jakarta.persistence.*;

@Entity
@Table(name = "motoristas")
public class Motorista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Embedded
    private Cpf cpf;

    @Column(name = "cnh_numero", nullable = false, unique = true, length = 11)
    private String cnhNumero;

    @Enumerated(EnumType.STRING)
    @Column(name = "cnh_categoria", nullable = false, length = 2)
    private CategoriaCnh cnhCategoria;

    @Column(length = 20)
    private String telefone;

    @Column(length = 120)
    private String email;

    @Column(nullable = false)
    private boolean ativo = true;

    public Motorista() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Cpf getCpf() { return cpf; }
    public void setCpf(Cpf cpf) { this.cpf = cpf; }
    public String getCnhNumero() { return cnhNumero; }
    public void setCnhNumero(String cnhNumero) { this.cnhNumero = cnhNumero; }
    public CategoriaCnh getCnhCategoria() { return cnhCategoria; }
    public void setCnhCategoria(CategoriaCnh cnhCategoria) { this.cnhCategoria = cnhCategoria; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
