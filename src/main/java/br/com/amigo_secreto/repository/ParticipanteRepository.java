
package br.com.amigo_secreto.repository;

import br.com.amigo_secreto.model.Participante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParticipanteRepository extends JpaRepository<Participante, Long> {

    List<Participante> findByGrupoId(Long grupoId);

    Optional<Participante> findByTokenAcessoHash(String tokenAcessoHash);

    Optional<Participante> findByIdAndGrupoId(Long id, Long grupoId);
    Optional<Participante> findByIdAndGrupo_Id(Long participanteId, Long grupoId);
}

