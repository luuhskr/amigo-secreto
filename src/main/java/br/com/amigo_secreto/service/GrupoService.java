
package br.com.amigo_secreto.service;

import br.com.amigo_secreto.dto.GrupoCriadoResponse;
import br.com.amigo_secreto.dto.GrupoRequest;
import br.com.amigo_secreto.dto.GrupoResponse;
import br.com.amigo_secreto.model.Grupo;
import br.com.amigo_secreto.repository.GrupoRepository;
import br.com.amigo_secreto.security.TokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GrupoService {

    private final GrupoRepository grupoRepository;
    private final TokenService tokenService;

    public GrupoService(
            GrupoRepository grupoRepository,
            TokenService tokenService
    ) {
        this.grupoRepository = grupoRepository;
        this.tokenService = tokenService;
    }

    @Transactional
    public GrupoCriadoResponse criarGrupo(GrupoRequest request) {

        validarValores(request);

        String token = tokenService.gerarToken();

        Grupo grupo = new Grupo();

        grupo.setNome(request.nome());
        grupo.setNomeOrganizador(request.nomeOrganizador());
        grupo.setDataEvento(request.dataEvento());
        grupo.setValorMinimo(request.valorMinimo());
        grupo.setValorMaximo(request.valorMaximo());
        grupo.setDescricao(request.descricao());

        grupo.setTokenOrganizadorHash(
                tokenService.gerarHash(token)
        );

        grupo.setSorteado(false);

        Grupo grupoSalvo = grupoRepository.save(grupo);

        GrupoResponse resposta = converterParaResponse(grupoSalvo);

        return new GrupoCriadoResponse(resposta, token);
    }

    private void validarValores(GrupoRequest request) {

        if (request.valorMinimo() != null
                && request.valorMaximo() != null
                && request.valorMinimo().compareTo(request.valorMaximo()) > 0) {

            throw new IllegalArgumentException(
                    "O valor mínimo não pode ser maior que o valor máximo."
            );
        }
    }

    private GrupoResponse converterParaResponse(Grupo grupo) {

        return new GrupoResponse(
                grupo.getId(),
                grupo.getNome(),
                grupo.getNomeOrganizador(),
                grupo.getDataEvento(),
                grupo.getValorMinimo(),
                grupo.getValorMaximo(),
                grupo.getDescricao()
        );
    }
}

