
package br.com.amigo_secreto.controller;

import br.com.amigo_secreto.dto.GrupoCriadoResponse;
import br.com.amigo_secreto.dto.GrupoRequest;
import br.com.amigo_secreto.service.GrupoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/grupos")
public class GrupoController {

    private final GrupoService grupoService;

    public GrupoController(GrupoService grupoService) {
        this.grupoService = grupoService;
    }

    @PostMapping
    public ResponseEntity<GrupoCriadoResponse> criarGrupo(
            @Valid @RequestBody GrupoRequest request
    ) {
        GrupoCriadoResponse resposta = grupoService.criarGrupo(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }
}
