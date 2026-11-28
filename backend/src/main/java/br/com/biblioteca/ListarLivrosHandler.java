package br.com.biblioteca;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;

import java.util.Comparator;
import java.util.List;

/** GET /livros: devolve 200 com os livros em ordem de título. */
public class ListarLivrosHandler implements RequestHandler<APIGatewayV2HTTPEvent, APIGatewayV2HTTPResponse> {

    private final LivroRepositorio repositorio;

    public ListarLivrosHandler() {
        this(new LivroRepositorioDynamo());
    }

    public ListarLivrosHandler(LivroRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public APIGatewayV2HTTPResponse handleRequest(APIGatewayV2HTTPEvent evento, Context contexto) {
        List<Livro> livros = repositorio.listar().stream()
                .sorted(Comparator.comparing(Livro::titulo, String.CASE_INSENSITIVE_ORDER))
                .toList();
        return Respostas.json(200, livros);
    }
}
