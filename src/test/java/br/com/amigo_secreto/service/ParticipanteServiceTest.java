
package br.com.amigo_secreto.service;

import br.com.amigo_secreto.dto.ParticipanteRequest;
import br.com.amigo_secreto.model.Grupo;
import br.com.amigo_secreto.model.Participante;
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
                        "token-de-participante",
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
                        1L,
                        "token-de-participante"
                )
        );

        verify(participanteRepository, never()).findByGrupoId(1L);
    }

    @Test
    void naoDeveRemoverComTokenInvalido() {

        Participante participante = mock(Participante.class);
        Grupo grupo = mock(Grupo.class);

        when(participanteRepository.findById(10L))
                .thenReturn(Optional.of(participante));

        when(participante.getGrupo()).thenReturn(grupo);
        when(grupo.getId()).thenReturn(1L);

        when(grupoRepository.findByIdComBloqueio(1L))
                .thenReturn(Optional.of(grupo));

        when(tokenService.validarToken(any(), any()))
                .thenReturn(false);

        assertThrows(
                SecurityException.class,
                () -> participanteService.remover(
                        10L,
                        "token-de-participante"
                )
        );

        verify(participanteRepository, never()).delete(any());
    }
}
