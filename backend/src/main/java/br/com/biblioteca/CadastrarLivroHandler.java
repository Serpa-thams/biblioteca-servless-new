package br.com.biblioteca;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

/** POST /livros: cadastra um livro (exige titulo e autor) e devolve 201. */
public class CadastrarLivroHandler implements RequestHandler<APIGatewayV2HTTPEvent, APIGatewayV2HTTPResponse> {

    private final LivroRepositorio repositorio;

    public CadastrarLivroHandler() {
        this(new LivroRepositorioDynamo());
    }

    public CadastrarLivroHandler(LivroRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public APIGatewayV2HTTPResponse handleRequest(APIGatewayV2HTTPEvent evento, Context contexto) {
        JsonObject json;
        try {
            JsonElement raiz = JsonParser.parseString(corpo(evento));
            if (!raiz.isJsonObject()) {
                return Respostas.erro(400, "O corpo deve ser um objeto JSON");
            }
            json = raiz.getAsJsonObject();
        } catch (RuntimeException e) {
            return Respostas.erro(400, "O corpo não é um JSON válido");
        }

        String titulo = texto(json, "titulo");
        String autor = texto(json, "autor");
        if (titulo == null) {
            return Respostas.erro(400, "O campo titulo é obrigatório");
        }
        if (autor == null) {
            return Respostas.erro(400, "O campo autor é obrigatório");
        }

        Livro livro = new Livro(UUID.randomUUID().toString(), titulo, autor);
        repositorio.salvar(livro);
        return Respostas.json(201, livro);
    }

    private static String corpo(APIGatewayV2HTTPEvent evento) {
        String corpo = evento.getBody();
        if (corpo == null || corpo.isBlank()) {
            throw new IllegalArgumentException("corpo vazio");
        }
        return evento.getIsBase64Encoded()
                ? new String(Base64.getDecoder().decode(corpo), StandardCharsets.UTF_8)
                : corpo;
    }

    /** Devolve o texto do campo, ou null se faltar, não for texto ou estiver em branco. */
    private static String texto(JsonObject json, String campo) {
        JsonElement valor = json.get(campo);
        if (valor == null || !valor.isJsonPrimitive() || !valor.getAsJsonPrimitive().isString()) {
            return null;
        }
        String texto = valor.getAsString().trim();
        return texto.isEmpty() ? null : texto;
    }
}
