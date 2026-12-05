const formulario = document.getElementById("formulario");
const botao = formulario.querySelector("button");
const areaErro = document.getElementById("erro");
const situacao = document.getElementById("situacao");
const lista = document.getElementById("livros");

function mostrarErro(contexto, erro) {
  console.error(contexto, erro);
  areaErro.textContent = `${contexto}: ${erro.message}`;
  areaErro.hidden = false;
}

function limparErro() {
  areaErro.textContent = "";
  areaErro.hidden = true;
}

// Chama a API e devolve o JSON. Lança erro se a rede falhar ou o status não for 2xx.
async function chamarApi(caminho, opcoes) {
  const resposta = await fetch(`${API_URL}${caminho}`, opcoes);
  if (!resposta.ok) {
    const corpo = await resposta.json().catch(() => ({}));
    throw new Error(corpo.erro || corpo.message || `HTTP ${resposta.status}`);
  }
  return resposta.json();
}

async function carregarLivros() {
  situacao.textContent = "Carregando...";
  situacao.hidden = false;
  try {
    const livros = await chamarApi("/livros");
    lista.replaceChildren(...livros.map((livro) => {
      const item = document.createElement("li");
      item.textContent = `${livro.titulo}, de ${livro.autor}`;
      return item;
    }));
    situacao.textContent = "Nenhum livro cadastrado.";
    situacao.hidden = livros.length > 0;
  } catch (erro) {
    situacao.textContent = "Não foi possível carregar o acervo.";
    mostrarErro("Erro ao listar os livros", erro);
  }
}

formulario.addEventListener("submit", async (evento) => {
  evento.preventDefault();
  limparErro();
  botao.disabled = true;
  try {
    await chamarApi("/livros", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        titulo: formulario.elements.titulo.value,
        autor: formulario.elements.autor.value,
      }),
    });
    formulario.reset();
    await carregarLivros();
  } catch (erro) {
    mostrarErro("Erro ao cadastrar o livro", erro);
  } finally {
    botao.disabled = false;
  }
});

carregarLivros();
