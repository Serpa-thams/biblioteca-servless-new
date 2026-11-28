package br.com.biblioteca;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OlaHandlerTest {

    @Test
    void respondeOkComMensagem() {
        APIGatewayV2HTTPResponse resposta =
                new OlaHandler().handleRequest(new APIGatewayV2HTTPEvent(), null);

        assertEquals(200, resposta.getStatusCode());
        JsonObject json = JsonParser.parseString(resposta.getBody()).getAsJsonObject();
        assertEquals("Olá da Biblioteca do Bairro!", json.get("mensagem").getAsString());
    }
}
