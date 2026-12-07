
package br.com.amigo_secreto.repository;

import br.com.amigo_secreto.model.Participante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParticipanteRepository extends JpaRepository<Participante, Long> {

    List<Participante> findByGrupoId(Long grupoId);

}
