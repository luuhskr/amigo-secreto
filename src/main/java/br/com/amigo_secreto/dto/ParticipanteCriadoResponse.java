
package br.com.amigo_secreto.dto;

public record ParticipanteCriadoResponse(
        ParticipanteResponse participante,
        String tokenAcesso
) {
}

