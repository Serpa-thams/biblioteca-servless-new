package br.com.biblioteca;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CadastrarLivroHandlerTest {

    private LivroRepositorioMemoria repositorio;
    private CadastrarLivroHandler handler;

    @BeforeEach
    void preparar() {
        repositorio = new LivroRepositorioMemoria();
        handler = new CadastrarLivroHandler(repositorio);
    }

    private APIGatewayV2HTTPResponse chamar(String corpo) {
        APIGatewayV2HTTPEvent evento = new APIGatewayV2HTTPEvent();
        evento.setBody(corpo);
        return handler.handleRequest(evento, null);
    }

    @Test
    void cadastroValidoDevolve201ComIdGerado() {
        APIGatewayV2HTTPResponse resposta = chamar("{\"titulo\":\"Dom Casmurro\",\"autor\":\"Machado de Assis\"}");

        assertEquals(201, resposta.getStatusCode());
        JsonObject json = JsonParser.parseString(resposta.getBody()).getAsJsonObject();
        assertNotNull(json.get("id"));
        assertEquals("Dom Casmurro", json.get("titulo").getAsString());
        assertEquals("Machado de Assis", json.get("autor").getAsString());
        assertEquals(1, repositorio.livros.size());
    }

    @Test
    void semTituloDevolve400() {
        APIGatewayV2HTTPResponse resposta = chamar("{\"autor\":\"Machado de Assis\"}");

        assertEquals(400, resposta.getStatusCode());
        assertTrue(resposta.getBody().contains("\"erro\""));
        assertTrue(repositorio.livros.isEmpty());
    }

    @Test
    void semAutorDevolve400() {
        APIGatewayV2HTTPResponse resposta = chamar("{\"titulo\":\"Dom Casmurro\"}");

        assertEquals(400, resposta.getStatusCode());
        assertTrue(repositorio.livros.isEmpty());
    }

    @Test
    void corpoQueNaoEJsonDevolve400() {
        APIGatewayV2HTTPResponse resposta = chamar("isto não é json");

        assertEquals(400, resposta.getStatusCode());
        assertTrue(resposta.getBody().contains("\"erro\""));
        assertTrue(repositorio.livros.isEmpty());
    }

    @Test
    void semCorpoDevolve400() {
        assertEquals(400, chamar(null).getStatusCode());
    }
}
