
package br.com.amigo_secreto.repository;

import br.com.amigo_secreto.model.Resultado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Optional;

public interface ResultadoRepository extends JpaRepository<Resultado, Long> {

    List<Resultado> findByGrupoId(Long grupoId);
    Optional<Resultado> findByParticipanteOrigemId(Long participanteId);

}

