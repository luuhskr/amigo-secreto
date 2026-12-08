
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

        Grupo grupo = grupoRepository.findByIdComBloqueio(grupoId)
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
                new ArrayList<>(
                        participanteRepository.findByGrupoId(grupoId)
                );

        if (participantes.size() < 2) {
            throw new IllegalStateException(
                    "O grupo precisa ter pelo menos dois participantes."
            );
        }

        List<Participante> destinos = gerarDestinosValidos(participantes);

        List<Resultado> resultados = new ArrayList<>();

        for (int i = 0; i < participantes.size(); i++) {

            Participante origem = participantes.get(i);
            Participante destino = destinos.get(i);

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

    private List<Participante> gerarDestinosValidos(
            List<Participante> participantes
    ) {
        List<Participante> destinos;

        boolean possuiAutoSorteio;

        do {
            destinos = new ArrayList<>(participantes);
            Collections.shuffle(destinos);

            possuiAutoSorteio = false;

            for (int i = 0; i < participantes.size(); i++) {
                if (participantes.get(i).getId()
                        .equals(destinos.get(i).getId())) {
                    possuiAutoSorteio = true;
                    break;
                }
            }

        } while (possuiAutoSorteio);

        return destinos;
    }
}
