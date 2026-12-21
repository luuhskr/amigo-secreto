
package br.com.amigo_secreto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AmigoSecretoIntegracaoTest {

    @Value("${local.server.port}")
    private int porta;

    private final HttpClient cliente = HttpClient.newHttpClient();

    private HttpResponse<String> enviar(
            String metodo,
            String caminho,
            String corpo,
            String nomeHeader,
            String valorHeader
    ) throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + porta + caminho))
                .header("Content-Type", "application/json");

        if (nomeHeader != null) {
            builder.header(nomeHeader, valorHeader);
        }

        switch (metodo) {
            case "POST" -> builder.POST(
                    HttpRequest.BodyPublishers.ofString(
                            corpo == null ? "" : corpo
                    )
            );
            case "GET" -> builder.GET();
            default -> throw new IllegalArgumentException("Método inválido");
        }

        return cliente.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString()
        );
    }

    private String extrair(String json, String campo) {
        Pattern pattern = Pattern.compile(
                "\"" + campo + "\"\\s*:\\s*\"([^\"]+)\""
        );
        Matcher matcher = pattern.matcher(json);

        assertTrue(matcher.find(), "Campo não encontrado: " + campo);
        return matcher.group(1);
    }

    private Long extrairId(String json) {
        Pattern pattern = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(json);

        assertTrue(matcher.find(), "ID não encontrado");
        return Long.parseLong(matcher.group(1));
    }

    @Test
    void deveExecutarFluxoCompletoDoAmigoSecreto() throws Exception {

        // 1. Criar grupo
        String grupoJson = """
                {
                    "nome": "Amigo Secreto Integração",
                    "nomeOrganizador": "Organizadora"
                }
                """;

        HttpResponse<String> grupoResponse = enviar(
                "POST", "/api/grupos", grupoJson, null, null
        );

        assertEquals(201, grupoResponse.statusCode());

        Long grupoId = extrairId(grupoResponse.body());
        String tokenOrganizador =
                extrair(grupoResponse.body(), "tokenOrganizador");

        // 2. Cadastrar participantes
        List<String> nomes = List.of("Ana", "Bruna", "Carla");
        List<String> tokens = new java.util.ArrayList<>();

        for (String nome : nomes) {
            String participanteJson = """
                    {"nome": "%s"}
                    """.formatted(nome);

            HttpResponse<String> response = enviar(
                    "POST",
                    "/api/grupos/" + grupoId + "/participantes",
                    participanteJson,
                    "X-Organizer-Token",
                    tokenOrganizador
            );

            assertEquals(201, response.statusCode());
            tokens.add(extrair(response.body(), "tokenAcesso"));
        }

        // 3. Realizar sorteio
        HttpResponse<String> sorteioResponse = enviar(
                "POST",
                "/api/grupos/" + grupoId + "/sorteio",
                "",
                "X-Organizer-Token",
                tokenOrganizador
        );

        assertEquals(200, sorteioResponse.statusCode());

        // 4. Consultar resultado de cada participante
        for (int i = 0; i < tokens.size(); i++) {
            HttpResponse<String> resultado = enviar(
                    "GET",
                    "/api/acesso/resultado",
                    null,
                    "X-Participant-Token",
                    tokens.get(i)
            );

            assertEquals(200, resultado.statusCode());
            assertTrue(resultado.body().contains(nomes.get(i)));
        }

        // 5. Organizador não pode consultar resultado individual
        HttpResponse<String> acessoNegado = enviar(
                "GET",
                "/api/acesso/resultado",
                null,
                "X-Participant-Token",
                tokenOrganizador
        );

        assertEquals(401, acessoNegado.statusCode());
    }
}
