
package br.com.amigo_secreto.service;

import br.com.amigo_secreto.model.Grupo;
import br.com.amigo_secreto.model.Participante;
import br.com.amigo_secreto.model.Resultado;
import br.com.amigo_secreto.repository.GrupoRepository;
import br.com.amigo_secreto.repository.ParticipanteRepository;
import br.com.amigo_secreto.repository.ResultadoRepository;
import br.com.amigo_secreto.security.TokenService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SorteioServiceTest {

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private ParticipanteRepository participanteRepository;

    @Mock
    private ResultadoRepository resultadoRepository;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private SorteioService sorteioService;

    @Test
    void deveRealizarSorteioSemRepetirParticipantes() {

        Grupo grupo = new Grupo();

        List<Participante> participantes = List.of(
                criarParticipante(1L, "Ana"),
                criarParticipante(2L, "Bruno"),
                criarParticipante(3L, "Carla")
        );

        when(grupoRepository.findByIdComBloqueio(1L))
                .thenReturn(Optional.of(grupo));

        when(tokenService.validarToken(any(), any()))
                .thenReturn(true);

        when(resultadoRepository.findByGrupoId(1L))
                .thenReturn(List.of());

        when(participanteRepository.findByGrupoId(1L))
                .thenReturn(participantes);

        List<Resultado> resultadosSalvos = new ArrayList<>();

        when(resultadoRepository.saveAll(any()))
                .thenAnswer(invocacao -> {
                    Iterable<Resultado> resultados =
                            invocacao.getArgument(0);

                    resultados.forEach(resultadosSalvos::add);

                    return resultadosSalvos;
                });

        int quantidade = sorteioService.realizarSorteio(
                1L,
                "token-organizador"
        );

        assertEquals(3, quantidade);
        assertEquals(3, resultadosSalvos.size());

        Set<Long> origens = new HashSet<>();
        Set<Long> destinos = new HashSet<>();

        for (Resultado resultado : resultadosSalvos) {

            Long idOrigem = resultado.getParticipanteOrigem().getId();
            Long idDestino = resultado.getParticipanteDestino().getId();

            assertNotEquals(idOrigem, idDestino);

            origens.add(idOrigem);
            destinos.add(idDestino);
        }

        Set<Long> idsEsperados = Set.of(1L, 2L, 3L);

        assertEquals(idsEsperados, origens);
        assertEquals(idsEsperados, destinos);

        assertTrue(grupo.isSorteado());

        verify(grupoRepository).findByIdComBloqueio(1L);
        verify(resultadoRepository).saveAll(any());
    }

    @Test
    void naoDeveSortearGrupoComMenosDeDoisParticipantes() {

        Grupo grupo = new Grupo();

        when(grupoRepository.findByIdComBloqueio(1L))
                .thenReturn(Optional.of(grupo));

        when(tokenService.validarToken(any(), any()))
                .thenReturn(true);

        when(resultadoRepository.findByGrupoId(1L))
                .thenReturn(List.of());

        when(participanteRepository.findByGrupoId(1L))
                .thenReturn(List.of(
                        criarParticipante(1L, "Ana")
                ));

        assertThrows(
                IllegalStateException.class,
                () -> sorteioService.realizarSorteio(
                        1L,
                        "token-organizador"
                )
        );

        verify(resultadoRepository, never()).saveAll(any());
    }

    private Participante criarParticipante(Long id, String nome) {

        Participante participante = new Participante();

        participante.setId(id);
        participante.setNome(nome);

        return participante;
    }
}
