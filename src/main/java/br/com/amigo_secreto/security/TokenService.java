
package br.com.amigo_secreto.security;

import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class TokenService {

    private final SecureRandom secureRandom = new SecureRandom();

    public String gerarToken() {
        byte[] bytes = new byte[32];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    public String gerarHash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return java.util.HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Não foi possível gerar o hash do token.", e
            );
        }
    }
    public boolean validarToken(String token, String hashArmazenado) {

        if (token == null || hashArmazenado == null) {
            return false;
        }

        String hashRecebido = gerarHash(token);

        return MessageDigest.isEqual(
                hashRecebido.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                hashArmazenado.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );
    }

