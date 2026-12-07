
package br.com.amigo_secreto.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ParticipanteRequest(

        @NotBlank(message = "O nome do participante é obrigatório.")
        @Size(max = 100)
        String nome

) {
}

