package br.com.biblioteca;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ListarLivrosHandlerTest {

    @Test
    void listaEmOrdemDeTitulo() {
        LivroRepositorioMemoria repositorio = new LivroRepositorioMemoria();
        repositorio.salvar(new Livro("1", "Vidas Secas", "Graciliano Ramos"));
        repositorio.salvar(new Livro("2", "Dom Casmurro", "Machado de Assis"));
        repositorio.salvar(new Livro("3", "Capitães da Areia", "Jorge Amado"));

        APIGatewayV2HTTPResponse resposta =
                new ListarLivrosHandler(repositorio).handleRequest(new APIGatewayV2HTTPEvent(), null);

        assertEquals(200, resposta.getStatusCode());
        JsonArray lista = JsonParser.parseString(resposta.getBody()).getAsJsonArray();
        assertEquals(3, lista.size());
        assertEquals("Capitães da Areia", lista.get(0).getAsJsonObject().get("titulo").getAsString());
        assertEquals("Dom Casmurro", lista.get(1).getAsJsonObject().get("titulo").getAsString());
        assertEquals("Vidas Secas", lista.get(2).getAsJsonObject().get("titulo").getAsString());
    }

    @Test
    void semLivrosDevolveListaVazia() {
        APIGatewayV2HTTPResponse resposta =
                new ListarLivrosHandler(new LivroRepositorioMemoria()).handleRequest(new APIGatewayV2HTTPEvent(), null);

        assertEquals(200, resposta.getStatusCode());
        assertEquals("[]", resposta.getBody());
    }
}
