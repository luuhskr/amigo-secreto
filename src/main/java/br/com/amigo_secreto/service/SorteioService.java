
package br.com.amigo_secreto.service;

import br.com.amigo_secreto.model.Grupo;
import br.com.amigo_secreto.model.Participante;
import br.com.amigo_secreto.model.Resultado;
import br.com.amigo_secreto.repository.GrupoRepository;
import br.com.amigo_secreto.repository.ParticipanteRepository;
import br.com.amigo_secreto.repository.ResultadoRepository;
import br.com.amigo_secreto.security.TokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class SorteioService {

    private final GrupoRepository grupoRepository;
    private final ParticipanteRepository participanteRepository;
    private final ResultadoRepository resultadoRepository;
    private final TokenService tokenService;

    public SorteioService(
            GrupoRepository grupoRepository,
            ParticipanteRepository participanteRepository,
            ResultadoRepository resultadoRepository,
            TokenService tokenService
    ) {
        this.grupoRepository = grupoRepository;
        this.participanteRepository = participanteRepository;
        this.resultadoRepository = resultadoRepository;
        this.tokenService = tokenService;
    }

    @Transactional
    public int realizarSorteio(Long grupoId, String tokenOrganizador) {

        Grupo grupo = grupoRepository.findById(grupoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Grupo não encontrado."
                ));

        boolean tokenValido = tokenService.validarToken(
                tokenOrganizador,
                grupo.getTokenOrganizadorHash()
        );

        if (!tokenValido) {
            throw new SecurityException(
                    "Token do organizador inválido."
            );
        }

        if (grupo.isSorteado()) {
            throw new IllegalStateException(
                    "Este grupo já realizou o sorteio."
            );
        }

        if (!resultadoRepository.findByGrupoId(grupoId).isEmpty()) {
            throw new IllegalStateException(
                    "Já existem resultados registrados para este grupo."
            );
        }

        List<Participante> participantes =
                new java.util.ArrayList<>(
                        participanteRepository.findByGrupoId(grupoId)
                );

        if (participantes.size() < 2) {
            throw new IllegalStateException(
                    "O grupo precisa ter pelo menos dois participantes."
            );
        }

        Collections.shuffle(participantes);

        int deslocamento = ThreadLocalRandom.current()
                .nextInt(1, participantes.size());

        List<Resultado> resultados = new ArrayList<>();

        for (int i = 0; i < participantes.size(); i++) {

            Participante origem = participantes.get(i);

            Participante destino = participantes.get(
                    (i + deslocamento) % participantes.size()
            );

            Resultado resultado = new Resultado();

            resultado.setGrupo(grupo);
            resultado.setParticipanteOrigem(origem);
            resultado.setParticipanteDestino(destino);

            resultados.add(resultado);
        }

        resultadoRepository.saveAll(resultados);

        grupo.setSorteado(true);
        grupoRepository.save(grupo);

        return resultados.size();
    }
}
