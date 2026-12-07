
package br.com.amigo_secreto.controller;

import br.com.amigo_secreto.dto.ResultadoIndividualResponse;
import br.com.amigo_secreto.service.AcessoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/acesso")
public class AcessoController {

    private final AcessoService acessoService;

    public AcessoController(AcessoService acessoService) {
        this.acessoService = acessoService;
    }

    @GetMapping("/resultado")
    public ResultadoIndividualResponse consultarResultado(
            @RequestHeader("X-Participant-Token") String token
    ) {
        return acessoService.consultarResultado(token);
    }
}
