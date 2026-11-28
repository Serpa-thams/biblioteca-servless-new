package br.com.biblioteca;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.google.gson.Gson;

import java.util.Map;

/** Monta as respostas JSON dos handlers. */
final class Respostas {

    private static final Gson GSON = new Gson();

    private Respostas() {
    }

    static APIGatewayV2HTTPResponse json(int status, Object corpo) {
        return APIGatewayV2HTTPResponse.builder()
                .withStatusCode(status)
                .withHeaders(Map.of("Content-Type", "application/json; charset=utf-8"))
                .withBody(GSON.toJson(corpo))
                .build();
    }

    static APIGatewayV2HTTPResponse erro(int status, String mensagem) {
        return json(status, Map.of("erro", mensagem));
    }
}
