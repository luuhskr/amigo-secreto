
package br.com.amigo_secreto.controller;

import br.com.amigo_secreto.dto.SorteioResponse;
import br.com.amigo_secreto.service.SorteioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/grupos")
public class SorteioController {

    private final SorteioService sorteioService;

    public SorteioController(SorteioService sorteioService) {
        this.sorteioService = sorteioService;
    }

    @PostMapping("/{grupoId}/sorteio")
    public ResponseEntity<SorteioResponse> realizarSorteio(
            @PathVariable Long grupoId,
            @RequestHeader("X-Organizer-Token") String tokenOrganizador
    ) {
        int quantidade = sorteioService.realizarSorteio(
                grupoId,
                tokenOrganizador
        );

        SorteioResponse resposta = new SorteioResponse(
                "Sorteio realizado com sucesso!",
                quantidade
        );

        return ResponseEntity.ok(resposta);
    }
}
