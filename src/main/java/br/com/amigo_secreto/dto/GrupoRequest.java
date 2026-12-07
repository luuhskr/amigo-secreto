
package br.com.amigo_secreto.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GrupoRequest(

        @NotBlank(message = "O nome do grupo é obrigatório.")
        @Size(max = 100)
        String nome,

        @NotBlank(message = "O nome do organizador é obrigatório.")
        @Size(max = 100)
        String nomeOrganizador,

        LocalDate dataEvento,

        @DecimalMin(value = "0.0", message = "O valor mínimo não pode ser negativo.")
        BigDecimal valorMinimo,

        @DecimalMin(value = "0.0", message = "O valor máximo não pode ser negativo.")
        BigDecimal valorMaximo,

        @Size(max = 500)
        String descricao

) {
}
