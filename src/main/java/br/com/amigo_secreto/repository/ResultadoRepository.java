
package br.com.amigo_secreto.repository;

import br.com.amigo_secreto.model.Resultado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResultadoRepository extends JpaRepository<Resultado, Long> {

    List<Resultado> findByGrupoId(Long grupoId);

}

