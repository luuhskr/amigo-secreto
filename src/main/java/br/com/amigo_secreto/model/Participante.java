
package br.com.amigo_secreto.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "participantes")
public class Participante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do participante é obrigatório.")
    @Column(nullable = false, length = 100)
    private String nome;

    @Column(name = "token_acesso_hash", unique = true, length = 64)
    private String tokenAcessoHash;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_id", nullable = false)
    private Grupo grupo;

    // Construtor vazio exigido pelo JPA
    public Participante() {
    }

    // Getters e Setters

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

    public String getTokenAcessoHash() {
        return tokenAcessoHash;
    }

    public void setTokenAcessoHash(String tokenAcessoHash) {
        this.tokenAcessoHash = tokenAcessoHash;
    }

    public Grupo getGrupo() {
        return grupo;
    }

    public void setGrupo(Grupo grupo) {
        this.grupo = grupo;
    }
}

