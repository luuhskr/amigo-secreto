
package br.com.amigo_secreto.controller;

import br.com.amigo_secreto.dto.ParticipanteCriadoResponse;
import br.com.amigo_secreto.dto.ParticipanteRequest;
import br.com.amigo_secreto.dto.ParticipanteResponse;
import br.com.amigo_secreto.service.ParticipanteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ParticipanteController {

    private final ParticipanteService participanteService;

    public ParticipanteController(
            ParticipanteService participanteService
    ) {
        this.participanteService = participanteService;
    }

    @PostMapping("/grupos/{grupoId}/participantes")
    public ResponseEntity<ParticipanteCriadoResponse> cadastrar(
            @PathVariable Long grupoId,
            @RequestHeader("X-Organizer-Token") String tokenOrganizador,
            @Valid @RequestBody ParticipanteRequest request
    ) {
        ParticipanteCriadoResponse resposta =
                participanteService.cadastrar(
                        grupoId,
                        tokenOrganizador,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }

    @GetMapping("/grupos/{grupoId}/participantes")
    public ResponseEntity<List<ParticipanteResponse>> listar(
            @PathVariable Long grupoId,
            @RequestHeader("X-Organizer-Token") String tokenOrganizador
    ) {
        return ResponseEntity.ok(
                participanteService.listar(
                        grupoId,
                        tokenOrganizador
                )
        );
    }

    @DeleteMapping(
            "/grupos/{grupoId}/participantes/{participanteId}"
    )
    public ResponseEntity<Void> remover(
            @PathVariable Long grupoId,
            @PathVariable Long participanteId,
            @RequestHeader("X-Organizer-Token") String tokenOrganizador
    ) {
        participanteService.remover(
                grupoId,
                participanteId,
                tokenOrganizador
        );

        return ResponseEntity.noContent().build();
    }
}
