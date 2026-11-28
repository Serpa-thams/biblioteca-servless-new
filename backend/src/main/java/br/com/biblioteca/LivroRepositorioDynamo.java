package br.com.biblioteca;

import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Guarda os livros no DynamoDB. O nome da tabela vem de TABELA_LIVROS. */
public class LivroRepositorioDynamo implements LivroRepositorio {

    private final DynamoDbClient dynamo;
    private final String tabela;

    public LivroRepositorioDynamo() {
        this(DynamoDbClient.builder().httpClient(UrlConnectionHttpClient.create()).build(),
                System.getenv("TABELA_LIVROS"));
    }

    LivroRepositorioDynamo(DynamoDbClient dynamo, String tabela) {
        this.dynamo = dynamo;
        this.tabela = tabela;
    }

    @Override
    public void salvar(Livro livro) {
        dynamo.putItem(PutItemRequest.builder()
                .tableName(tabela)
                .item(Map.of(
                        "id", AttributeValue.fromS(livro.id()),
                        "titulo", AttributeValue.fromS(livro.titulo()),
                        "autor", AttributeValue.fromS(livro.autor())))
                .build());
    }

    @Override
    public List<Livro> listar() {
        List<Livro> livros = new ArrayList<>();
        Map<String, AttributeValue> inicio = null;
        do {
            ScanResponse pagina = dynamo.scan(ScanRequest.builder()
                    .tableName(tabela)
                    .exclusiveStartKey(inicio)
                    .build());
            for (Map<String, AttributeValue> item : pagina.items()) {
                livros.add(new Livro(item.get("id").s(), item.get("titulo").s(), item.get("autor").s()));
            }
            inicio = pagina.hasLastEvaluatedKey() ? pagina.lastEvaluatedKey() : null;
        } while (inicio != null);
        return livros;
    }
}
