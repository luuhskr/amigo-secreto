
package br.com.amigo_secreto.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "resultados",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_resultado_origem",
                        columnNames = "participante_origem_id"
                ),
                @UniqueConstraint(
                        name = "uk_resultado_destino",
                        columnNames = "participante_destino_id"
                )
        }
)
public class Resultado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_id", nullable = false)
    private Grupo grupo;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "participante_origem_id",
            nullable = false
    )
    private Participante participanteOrigem;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "participante_destino_id",
            nullable = false
    )
    private Participante participanteDestino;

    public Resultado() {
    }

    public Long getId() {
        return id;
    }

    public Grupo getGrupo() {
        return grupo;
    }

    public void setGrupo(Grupo grupo) {
        this.grupo = grupo;
    }

    public Participante getParticipanteOrigem() {
        return participanteOrigem;
    }

    public void setParticipanteOrigem(Participante participanteOrigem) {
        this.participanteOrigem = participanteOrigem;
    }

    public Participante getParticipanteDestino() {
        return participanteDestino;
    }

    public void setParticipanteDestino(Participante participanteDestino) {
        this.participanteDestino = participanteDestino;
    }
}

