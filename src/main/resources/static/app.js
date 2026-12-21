
const API = "";

const views = {
    home: document.getElementById("homeView"),
    create: document.getElementById("createView"),
    organizer: document.getElementById("organizerView"),
    result: document.getElementById("resultView")
};

let grupoId = null;
let tokenOrganizador = null;
let sorteado = false;
let participantes = [];

function mostrarView(nome) {
    Object.values(views).forEach(view => view.classList.add("hidden"));
    views[nome].classList.remove("hidden");
    window.scrollTo({ top: 0, behavior: "smooth" });
}

function mensagem(texto) {
    const elemento = document.getElementById("message");
    elemento.textContent = texto;
    elemento.classList.remove("hidden");

    clearTimeout(mensagem.timer);
    mensagem.timer = setTimeout(() => {
        elemento.classList.add("hidden");
    }, 3500);
}

async function requisicao(caminho, opcoes = {}) {
    const resposta = await fetch(API + caminho, opcoes);

    if (!resposta.ok) {
        let detalhe = "Não foi possível concluir a operação.";

        try {
            const erro = await resposta.json();
            detalhe = erro.mensagem || detalhe;
        } catch {
            // Mantém a mensagem padrão.
        }

        throw new Error(detalhe);
    }

    if (resposta.status === 204) return null;

    return resposta.json();
}

function cabecalhoOrganizador() {
    return {
        "Content-Type": "application/json",
        "X-Organizer-Token": tokenOrganizador
    };
}

function mostrarOrganizador() {
    document.getElementById("groupTitle").textContent =
        sessionStorage.getItem("grupoNome") || "Nosso amigo secreto";

    document.getElementById("groupDescription").textContent =
        sessionStorage.getItem("grupoDescricao") ||
        "Agora é hora de reunir todo mundo.";

    mostrarView("organizer");
    carregarParticipantes();
}

async function criarGrupo(evento) {
    evento.preventDefault();

    const dados = Object.fromEntries(new FormData(evento.target));

    ["dataEvento", "valorMinimo", "valorMaximo", "descricao"].forEach(campo => {
        if (!dados[campo]) delete dados[campo];
    });

    if (dados.valorMinimo) dados.valorMinimo = Number(dados.valorMinimo);
    if (dados.valorMaximo) dados.valorMaximo = Number(dados.valorMaximo);

    try {
        const resposta = await requisicao("/api/grupos", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(dados)
        });

        grupoId = resposta.grupo.id;
        tokenOrganizador = resposta.tokenOrganizador;

        sessionStorage.setItem("grupoId", grupoId);
        sessionStorage.setItem("tokenOrganizador", tokenOrganizador);
        sessionStorage.setItem("grupoNome", resposta.grupo.nome);
        sessionStorage.setItem("grupoDescricao", resposta.grupo.descricao || "");

        mostrarOrganizador();
        mensagem("Grupo criado! Agora vamos reunir os participantes.");
    } catch (erro) {
        mensagem(erro.message);
    }
}

async function carregarParticipantes() {
    try {
        participantes = await requisicao(
            `/api/grupos/${grupoId}/participantes`,
            { headers: cabecalhoOrganizador() }
        );

        renderizarParticipantes();
    } catch (erro) {
        mensagem(erro.message);
    }
}

function renderizarParticipantes() {
    const lista = document.getElementById("participantList");
    const vazio = document.getElementById("emptyParticipants");

    lista.innerHTML = "";
    vazio.classList.toggle("hidden", participantes.length > 0);

    document.getElementById("participantCount").textContent =
        `${participantes.length} ${participantes.length === 1 ? "pessoa" : "pessoas"}`;

    participantes.forEach(participante => {
        const item = document.createElement("li");

        const nome = document.createElement("span");
        nome.textContent = participante.nome;
        item.appendChild(nome);

        if (!sorteado) {
            const remover = document.createElement("button");
            remover.className = "remove-person";
            remover.type = "button";
            remover.textContent = "×";
            remover.title = "Remover participante";
            remover.addEventListener("click", () => removerParticipante(participante.id));
            item.appendChild(remover);
        }

        lista.appendChild(item);
    });

    document.getElementById("drawButton").disabled =
        sorteado || participantes.length < 2;

    document.getElementById("participantForm").classList.toggle("hidden", sorteado);

    document.getElementById("drawHint").textContent = sorteado
        ? "O sorteio já foi realizado!"
        : participantes.length < 2
            ? "Adicione pelo menos duas pessoas para realizar o sorteio."
            : "Tudo pronto? O sorteio está esperando.";
}

async function adicionarParticipante(evento) {
    evento.preventDefault();

    const formulario = evento.target;
    const nome = formulario.nome.value.trim();

    if (!nome) return;

    try {
        const resposta = await requisicao(
            `/api/grupos/${grupoId}/participantes`,
            {
                method: "POST",
                headers: cabecalhoOrganizador(),
                body: JSON.stringify({ nome })
            }
        );

        formulario.reset();
        await carregarParticipantes();

        // O token só é entregue nesta resposta. O link fica no fragmento
        // da URL e não é enviado automaticamente ao servidor.
        const link = `${location.origin}${location.pathname}#token=${encodeURIComponent(resposta.tokenAcesso)}`;

        mostrarLinkDoParticipante(resposta.participante.nome, link);
    } catch (erro) {
        mensagem(erro.message);
    }
}

function mostrarLinkDoParticipante(nome, link) {
    const compartilhar = confirm(
        `${nome} foi cadastrado!\n\nDeseja copiar o link individual de acesso?`
    );

    if (compartilhar) {
        navigator.clipboard.writeText(link)
            .then(() => mensagem("Link copiado! Envie diretamente ao participante."))
            .catch(() => window.prompt("Copie o link do participante:", link));
    }
}

async function removerParticipante(id) {
    if (!confirm("Deseja remover este participante?")) return;

    try {
        await requisicao(
            `/api/grupos/${grupoId}/participantes/${id}`,
            {
                method: "DELETE",
                headers: cabecalhoOrganizador()
            }
        );

        await carregarParticipantes();
        mensagem("Participante removido.");
    } catch (erro) {
        mensagem(erro.message);
    }
}

async function realizarSorteio() {
    if (participantes.length < 2) {
        mensagem("São necessárias pelo menos duas pessoas.");
        return;
    }

    if (!confirm("Tem certeza? Depois do sorteio, a lista não poderá ser alterada.")) {
        return;
    }

    const botao = document.getElementById("drawButton");
    botao.disabled = true;
    botao.textContent = "Realizando o sorteio...";

    try {
        await requisicao(`/api/grupos/${grupoId}/sorteio`, {
            method: "POST",
            headers: cabecalhoOrganizador()
        });

        sorteado = true;
        renderizarParticipantes();
        mensagem("Sorteio realizado com sucesso! Cada participante pode abrir seu link.");
    } catch (erro) {
        mensagem(erro.message);
        botao.disabled = false;
        botao.innerHTML = 'Realizar o sorteio <span>✳</span>';
    }
}

async function consultarResultado(token) {
    mostrarView("result");

    document.getElementById("envelopeButton").disabled = true;
    document.getElementById("openInstruction").textContent = "CARREGANDO SUA CARTA...";

    try {
        const resultado = await requisicao("/api/acesso/resultado", {
            headers: { "X-Participant-Token": token }
        });

        document.getElementById("drawnName").textContent =
            resultado.nomeSorteado;

        document.getElementById("resultGroup").textContent =
            resultado.nomeGrupo;

        document.getElementById("envelopeButton").disabled = false;
        document.getElementById("openInstruction").textContent =
            "TOQUE PARA ABRIR";
    } catch (erro) {
        document.getElementById("openInstruction").textContent =
            "NÃO FOI POSSÍVEL ABRIR A CARTA";
        mensagem(erro.message);
    }
}

function abrirCarta() {
    const envelope = document.getElementById("envelopeButton");

    if (envelope.disabled) return;

    envelope.classList.add("opened");
    document.getElementById("openInstruction").textContent = "SEU SEGREDO FOI REVELADO";
    document.getElementById("resultFootnote").classList.remove("hidden");
    envelope.disabled = true;
}

function iniciar() {
    const tokenUrl = new URLSearchParams(location.hash.slice(1)).get("token");

    if (tokenUrl) {
        consultarResultado(tokenUrl);
        return;
    }

    grupoId = sessionStorage.getItem("grupoId");
    tokenOrganizador = sessionStorage.getItem("tokenOrganizador");

    if (grupoId && tokenOrganizador) {
        mostrarOrganizador();
    } else {
        mostrarView("home");
    }
}

document.getElementById("startButton").addEventListener("click", () => {
    mostrarView("create");
});

document.getElementById("groupForm").addEventListener("submit", criarGrupo);
document.getElementById("participantForm").addEventListener("submit", adicionarParticipante);
document.getElementById("drawButton").addEventListener("click", realizarSorteio);
document.getElementById("envelopeButton").addEventListener("click", abrirCarta);

document.querySelectorAll("[data-back]").forEach(botao => {
    botao.addEventListener("click", () => mostrarView("home"));
});

document.getElementById("newGroupButton").addEventListener("click", () => {
    if (!confirm("Deseja sair deste grupo neste navegador?")) return;

    sessionStorage.removeItem("grupoId");
    sessionStorage.removeItem("tokenOrganizador");
    sessionStorage.removeItem("grupoNome");
    sessionStorage.removeItem("grupoDescricao");

    grupoId = null;
    tokenOrganizador = null;
    sorteado = false;

    document.getElementById("groupForm").reset();
    mostrarView("home");
});

iniciar();
