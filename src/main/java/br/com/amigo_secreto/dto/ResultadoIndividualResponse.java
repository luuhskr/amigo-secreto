
package br.com.amigo_secreto.dto;

import java.time.LocalDate;

public record ResultadoIndividualResponse(
        String nomeGrupo,
        String nomeParticipante,
        String nomeSorteado,
        LocalDate dataEvento
) {}
