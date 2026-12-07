
package br.com.amigo_secreto.dto;

public record GrupoCriadoResponse(
        GrupoResponse grupo,
        String tokenOrganizador
) {
}

