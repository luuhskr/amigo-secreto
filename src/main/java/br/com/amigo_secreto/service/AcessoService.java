
package br.com.amigo_secreto.service;

import br.com.amigo_secreto.dto.ResultadoIndividualResponse;
import br.com.amigo_secreto.model.Grupo;
import br.com.amigo_secreto.model.Participante;
import br.com.amigo_secreto.model.Resultado;
import br.com.amigo_secreto.repository.ParticipanteRepository;
import br.com.amigo_secreto.repository.ResultadoRepository;
import br.com.amigo_secreto.security.TokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AcessoService {

    private final ParticipanteRepository participanteRepository;
    private final ResultadoRepository resultadoRepository;
    private final TokenService tokenService;

    public AcessoService(
            ParticipanteRepository participanteRepository,
            ResultadoRepository resultadoRepository,
            TokenService tokenService
    ) {
        this.participanteRepository = participanteRepository;
        this.resultadoRepository = resultadoRepository;
        this.tokenService = tokenService;
    }

    @Transactional(readOnly = true)
    public ResultadoIndividualResponse consultarResultado(String token) {

        if (token == null || token.isBlank()) {
            throw new SecurityException("Token de acesso inválido.");
        }

        String tokenHash = tokenService.gerarHash(token);

        Participante participante = participanteRepository
                .findByTokenAcessoHash(tokenHash)
                .orElseThrow(() -> new SecurityException(
                        "Token de acesso inválido."
                ));

        Grupo grupo = participante.getGrupo();

        if (!grupo.isSorteado()) {
            throw new IllegalStateException(
                    "O sorteio deste grupo ainda não foi realizado."
            );
        }

        Resultado resultado = resultadoRepository
                .findByParticipanteOrigemId(participante.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Resultado individual não encontrado."
                ));

        return new ResultadoIndividualResponse(
                grupo.getNome(),
                participante.getNome(),
                resultado.getParticipanteDestino().getNome(),
                grupo.getDataEvento()
        );
    }
}
