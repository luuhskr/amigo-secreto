
package br.com.amigo_secreto.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErroResponse(
            LocalDateTime timestamp,
            int status,
            String erro,
            String mensagem
    ) {}

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ErroResponse> tratarSeguranca(
            SecurityException exception
    ) {
        return criarResposta(
                HttpStatus.UNAUTHORIZED,
                "Não autorizado",
                exception.getMessage()
        );
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErroResponse> tratarCabecalhoAusente(
            MissingRequestHeaderException exception
    ) {
        String nomeCabecalho = exception.getHeaderName();

        boolean cabecalhoDeToken =
                "X-Organizer-Token".equalsIgnoreCase(nomeCabecalho)
                        || "X-Participant-Token".equalsIgnoreCase(nomeCabecalho);

        if (cabecalhoDeToken) {
            return criarResposta(
                    HttpStatus.UNAUTHORIZED,
                    "Não autorizado",
                    "O token de acesso é obrigatório."
            );
        }

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "Um cabeçalho obrigatório não foi enviado."
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> tratarArgumentoInvalido(
            IllegalArgumentException exception
    ) {
        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                exception.getMessage()
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErroResponse> tratarEstadoInvalido(
            IllegalStateException exception
    ) {
        return criarResposta(
                HttpStatus.CONFLICT,
                "Operação não permitida",
                exception.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValidacao(
            MethodArgumentNotValidException exception
    ) {
        String mensagem = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro -> erro.getDefaultMessage())
                .findFirst()
                .orElse("Verifique os dados enviados.");

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Erro de validação",
                mensagem
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarCorpoInvalido(
            HttpMessageNotReadableException exception
    ) {
        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Dados inválidos",
                "O conteúdo enviado está ausente ou em formato inválido."
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarErroInterno(
            Exception exception
    ) {
        return criarResposta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno",
                "Ocorreu um erro inesperado. Tente novamente mais tarde."
        );
    }

    private ResponseEntity<ErroResponse> criarResposta(
            HttpStatus status,
            String erro,
            String mensagem
    ) {
        ErroResponse resposta = new ErroResponse(
                LocalDateTime.now(),
                status.value(),
                erro,
                mensagem
        );

        return ResponseEntity.status(status).body(resposta);
    }
}
