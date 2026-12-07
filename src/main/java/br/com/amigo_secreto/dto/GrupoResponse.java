
package br.com.amigo_secreto.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GrupoResponse(

        Long id,
        String nome,
        String nomeOrganizador,
        LocalDate dataEvento,
        BigDecimal valorMinimo,
        BigDecimal valorMaximo,
        String descricao

) {
}

