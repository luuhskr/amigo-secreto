
package br.com.amigo_secreto.service;

import br.com.amigo_secreto.dto.ParticipanteRequest;
import br.com.amigo_secreto.model.Grupo;
import br.com.amigo_secreto.repository.GrupoRepository;
import br.com.amigo_secreto.repository.ParticipanteRepository;
import br.com.amigo_secreto.security.TokenService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParticipanteServiceTest {

    @Mock
    private ParticipanteRepository participanteRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private ParticipanteService participanteService;

    @Test
    void naoDeveCadastrarComTokenInvalido() {
        Grupo grupo = mock(Grupo.class);

        when(grupoRepository.findByIdComBloqueio(1L))
                .thenReturn(Optional.of(grupo));

        when(tokenService.validarToken(any(), any()))
                .thenReturn(false);

        assertThrows(
                SecurityException.class,
                () -> participanteService.cadastrar(
                        1L,
                        "token-invalido",
                        new ParticipanteRequest("Ana")
                )
        );

        verify(participanteRepository, never()).save(any());
    }

    @Test
    void naoDeveListarComTokenInvalido() {
        Grupo grupo = mock(Grupo.class);

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(tokenService.validarToken(any(), any()))
                .thenReturn(false);

        assertThrows(
                SecurityException.class,
                () -> participanteService.listar(
                        1L, "token-invalido"
                )
        );

        verify(participanteRepository, never()).findByGrupoId(1L);
    }

    @Test
    void naoDeveRemoverComTokenInvalido() {

        Grupo grupo = mock(Grupo.class);

        when(grupoRepository.findByIdComBloqueio(1L))
                .thenReturn(Optional.of(grupo));

        when(tokenService.validarToken(any(), any()))
                .thenReturn(false);

        assertThrows(
                SecurityException.class,
                () -> participanteService.remover(
                        1L,
                        10L,
                        "token-invalido"
                )
        );

        verify(participanteRepository, never())
                .findByIdAndGrupo_Id(any(), any());

        verify(participanteRepository, never())
                .delete(any());
    }
    @Test
    void naoDeveRemoverParticipanteDeOutroGrupo() {
        Grupo grupo = mock(Grupo.class);

        when(grupoRepository.findByIdComBloqueio(1L))
                .thenReturn(Optional.of(grupo));

        when(tokenService.validarToken(any(), any()))
                .thenReturn(true);

        when(grupo.isSorteado()).thenReturn(false);

        when(participanteRepository.findByIdAndGrupo_Id(10L, 1L))
                .thenReturn(Optional.empty());
        assertThrows(
                IllegalArgumentException.class,
                () -> participanteService.remover(
                        1L, 10L, "token-valido"
                )
        );

        verify(participanteRepository, never()).delete(any());
    }
}
