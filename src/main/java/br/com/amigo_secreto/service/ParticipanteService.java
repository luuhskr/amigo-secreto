
package br.com.amigo_secreto.service;

import br.com.amigo_secreto.dto.ParticipanteCriadoResponse;
import br.com.amigo_secreto.dto.ParticipanteRequest;
import br.com.amigo_secreto.dto.ParticipanteResponse;
import br.com.amigo_secreto.model.Grupo;
import br.com.amigo_secreto.model.Participante;
import br.com.amigo_secreto.repository.GrupoRepository;
import br.com.amigo_secreto.repository.ParticipanteRepository;
import br.com.amigo_secreto.security.TokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ParticipanteService {

    private final ParticipanteRepository participanteRepository;
    private final GrupoRepository grupoRepository;
    private final TokenService tokenService;

    public ParticipanteService(
            ParticipanteRepository participanteRepository,
            GrupoRepository grupoRepository,
            TokenService tokenService
    ) {
        this.participanteRepository = participanteRepository;
        this.grupoRepository = grupoRepository;
        this.tokenService = tokenService;
    }

    @Transactional
    public ParticipanteCriadoResponse cadastrar(
            Long grupoId,
            String tokenOrganizador,
            ParticipanteRequest request
    ) {

        Grupo grupo = buscarGrupoAutorizadoComBloqueio(
                grupoId,
                tokenOrganizador
        );

        if (grupo.isSorteado()) {
            throw new IllegalStateException(
                    "Não é possível cadastrar participantes após o sorteio."
            );
        }

        String token = tokenService.gerarToken();

        Participante participante = new Participante();

        participante.setNome(request.nome());
        participante.setGrupo(grupo);
        participante.setTokenAcessoHash(tokenService.gerarHash(token));

        Participante salvo = participanteRepository.save(participante);

        ParticipanteResponse resposta = converterParaResponse(salvo);

        return new ParticipanteCriadoResponse(resposta, token);
    }

    @Transactional(readOnly = true)
    public List<ParticipanteResponse> listar(
            Long grupoId,
            String tokenOrganizador
    ) {

        buscarGrupoAutorizado(grupoId, tokenOrganizador);

        return participanteRepository.findByGrupoId(grupoId)
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    @Transactional
    public void remover(
            Long participanteId,
            String tokenOrganizador
    ) {

        // Primeiro, descobrimos a qual grupo o participante pertence.
        Participante participante = participanteRepository.findById(participanteId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Participante não encontrado."
                ));

        Long grupoId = participante.getGrupo().getId();

        // Bloqueamos o grupo antes de permitir a remoção.
        Grupo grupo = buscarGrupoAutorizadoComBloqueio(
                grupoId,
                tokenOrganizador
        );

        // Buscamos novamente depois de obter o bloqueio.
        participante = participanteRepository.findById(participanteId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Participante não encontrado."
                ));

        if (!participante.getGrupo().getId().equals(grupo.getId())) {
            throw new IllegalStateException(
                    "O participante não pertence a este grupo."
            );
        }

        if (grupo.isSorteado()) {
            throw new IllegalStateException(
                    "Não é possível remover participantes após o sorteio."
            );
        }

        participanteRepository.delete(participante);
    }

    private Grupo buscarGrupoAutorizado(
            Long grupoId,
            String tokenOrganizador
    ) {

        Grupo grupo = grupoRepository.findById(grupoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Grupo não encontrado."
                ));

        validarTokenOrganizador(grupo, tokenOrganizador);

        return grupo;
    }

    private Grupo buscarGrupoAutorizadoComBloqueio(
            Long grupoId,
            String tokenOrganizador
    ) {

        Grupo grupo = grupoRepository.findByIdComBloqueio(grupoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Grupo não encontrado."
                ));

        validarTokenOrganizador(grupo, tokenOrganizador);

        return grupo;
    }

    private void validarTokenOrganizador(
            Grupo grupo,
            String tokenOrganizador
    ) {

        boolean tokenValido = tokenService.validarToken(
                tokenOrganizador,
                grupo.getTokenOrganizadorHash()
        );

        if (!tokenValido) {
            throw new SecurityException(
                    "Token do organizador inválido."
            );
        }
    }

    private ParticipanteResponse converterParaResponse(
            Participante participante
    ) {

        return new ParticipanteResponse(
                participante.getId(),
                participante.getNome()
        );
    }
}
