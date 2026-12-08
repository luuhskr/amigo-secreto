
package br.com.amigo_secreto.service;

import br.com.amigo_secreto.dto.ResultadoIndividualResponse;
import br.com.amigo_secreto.model.Grupo;
import br.com.amigo_secreto.model.Participante;
import br.com.amigo_secreto.model.Resultado;
import br.com.amigo_secreto.repository.ParticipanteRepository;
import br.com.amigo_secreto.repository.ResultadoRepository;
import br.com.amigo_secreto.security.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AcessoServiceTest {

    @Mock
    private ParticipanteRepository participanteRepository;

    @Mock
    private ResultadoRepository resultadoRepository;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AcessoService acessoService;

    @Test
    void deveConsultarResultadoComTokenValido() {
        String token = "token-valido";
        String hash = "hash-do-token";

        Grupo grupo = mock(Grupo.class);
        Participante participante = mock(Participante.class);
        Participante sorteado = mock(Participante.class);
        Resultado resultado = mock(Resultado.class);

        when(tokenService.gerarHash(token)).thenReturn(hash);
        when(participanteRepository.findByTokenAcessoHash(hash))
                .thenReturn(Optional.of(participante));

        when(participante.getGrupo()).thenReturn(grupo);
        when(participante.getId()).thenReturn(1L);
        when(participante.getNome()).thenReturn("Ana");

        when(grupo.isSorteado()).thenReturn(true);
        when(grupo.getNome()).thenReturn("Amigo Secreto");
        when(grupo.getDataEvento()).thenReturn(LocalDate.of(2026, 12, 20));

        when(resultadoRepository.findByParticipanteOrigemId(1L))
                .thenReturn(Optional.of(resultado));

        when(resultado.getParticipanteDestino()).thenReturn(sorteado);
        when(sorteado.getNome()).thenReturn("Beatriz");

        ResultadoIndividualResponse resposta =
                acessoService.consultarResultado(token);

        assertEquals("Amigo Secreto", resposta.nomeGrupo());
        assertEquals("Ana", resposta.nomeParticipante());
        assertEquals("Beatriz", resposta.nomeSorteado());
        assertEquals(LocalDate.of(2026, 12, 20), resposta.dataEvento());
    }

    @Test
    void naoDeveAceitarTokenInvalido() {
        String token = "token-invalido";
        String hash = "hash-invalido";

        when(tokenService.gerarHash(token)).thenReturn(hash);
        when(participanteRepository.findByTokenAcessoHash(hash))
                .thenReturn(Optional.empty());

        assertThrows(
                SecurityException.class,
                () -> acessoService.consultarResultado(token)
        );

        verify(resultadoRepository, never())
                .findByParticipanteOrigemId(anyLong());
    }

    @Test
    void naoDeveConsultarResultadoAntesDoSorteio() {
        String token = "token-valido";
        String hash = "hash-do-token";

        Participante participante = mock(Participante.class);
        Grupo grupo = mock(Grupo.class);

        when(tokenService.gerarHash(token)).thenReturn(hash);
        when(participanteRepository.findByTokenAcessoHash(hash))
                .thenReturn(Optional.of(participante));

        when(participante.getGrupo()).thenReturn(grupo);
        when(grupo.isSorteado()).thenReturn(false);

        assertThrows(
                IllegalStateException.class,
                () -> acessoService.consultarResultado(token)
        );

        verify(resultadoRepository, never())
                .findByParticipanteOrigemId(anyLong());
    }

    @Test
    void naoDeveAceitarTokenDoOrganizador() {

        String tokenOrganizador = "token-do-organizador";
        String hashOrganizador = "hash-do-organizador";

        when(tokenService.gerarHash(tokenOrganizador))
                .thenReturn(hashOrganizador);

        // O hash do organizador não existe entre os tokens dos participantes.
        when(participanteRepository.findByTokenAcessoHash(hashOrganizador))
                .thenReturn(Optional.empty());

        assertThrows(
                SecurityException.class,
                () -> acessoService.consultarResultado(tokenOrganizador)
        );

        verify(participanteRepository)
                .findByTokenAcessoHash(hashOrganizador);

        verify(resultadoRepository, never())
                .findByParticipanteOrigemId(anyLong());
    }
}
