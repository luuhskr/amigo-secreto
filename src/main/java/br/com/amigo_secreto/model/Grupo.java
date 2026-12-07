
package br.com.amigo_secreto.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "grupos")
public class Grupo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do grupo é obrigatório.")
    @Column(nullable = false, length = 100)
    private String nome;

    @NotBlank(message = "O nome do organizador é obrigatório.")
    @Column(nullable = false, length = 100)
    private String nomeOrganizador;

    private LocalDate dataEvento;

    @DecimalMin(value = "0.0", message = "O valor mínimo não pode ser negativo.")
    private BigDecimal valorMinimo;

    @DecimalMin(value = "0.0", message = "O valor máximo não pode ser negativo.")
    private BigDecimal valorMaximo;

    @Column(length = 500)
    private String descricao;

    // Construtor vazio exigido pelo JPA
    public Grupo() {
    }

    // Getters e Setters

    @Column(name = "token_organizador_hash", nullable = false, unique = true, length = 64)
    private String tokenOrganizadorHash;

    @Column(nullable = false)
    private boolean sorteado = false;

    public String getTokenOrganizadorHash() {
        return tokenOrganizadorHash;
    }

    public void setTokenOrganizadorHash(String tokenOrganizadorHash) {
        this.tokenOrganizadorHash = tokenOrganizadorHash;
    }

    public boolean isSorteado() {
        return sorteado;
    }

    public void setSorteado(boolean sorteado) {
        this.sorteado = sorteado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNomeOrganizador() {
        return nomeOrganizador;
    }

    public void setNomeOrganizador(String nomeOrganizador) {
        this.nomeOrganizador = nomeOrganizador;
    }

    public LocalDate getDataEvento() {
        return dataEvento;
    }

    public void setDataEvento(LocalDate dataEvento) {
        this.dataEvento = dataEvento;
    }

    public BigDecimal getValorMinimo() {
        return valorMinimo;
    }

    public void setValorMinimo(BigDecimal valorMinimo) {
        this.valorMinimo = valorMinimo;
    }

    public BigDecimal getValorMaximo() {
        return valorMaximo;
    }

    public void setValorMaximo(BigDecimal valorMaximo) {
        this.valorMaximo = valorMaximo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
