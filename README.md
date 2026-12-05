# Biblioteca do Bairro

Cadastro e listagem de livros que roda na AWS sem servidor para administrar. Projeto de estudo de backend com Java e arquitetura serverless.

**Página publicada:** https://biblioteca-servless-new-frontend.vercel.app

## Tecnologias

- Java 21 puro, em funções AWS Lambda
- Amazon API Gateway (HTTP API)
- Amazon DynamoDB, com cobrança por uso
- Serverless Framework v3
- GitHub Actions para testes e publicação
- HTML, CSS e JavaScript sem framework e sem build, na Vercel
- Maven Wrapper e JUnit 5

## Arquitetura

```mermaid
flowchart LR
    N[Navegador] --> V[Página na Vercel]
    N --> G[API Gateway]
    G -->|GET /ola| O[Lambda ola]
    G -->|POST /livros| C[Lambda cadastrarLivro]
    G -->|GET /livros| L[Lambda listarLivros]
    C -->|PutItem| T[(DynamoDB)]
    L -->|Scan| T
```

## API

| Método | Rota | O que faz | Respostas |
|---|---|---|---|
| `GET` | `/ola` | Devolve uma mensagem de saudação | `200` |
| `GET` | `/livros` | Lista os livros em ordem de título | `200` |
| `POST` | `/livros` | Cadastra um livro (`titulo` e `autor` obrigatórios) | `201` ou `400` |

Exemplo de cadastro, trocando `$API` pelo endereço gerado na publicação:

```bash
curl -X POST "$API/livros" \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Dom Casmurro","autor":"Machado de Assis"}'
```

```json
{ "id": "<gerado pela API>", "titulo": "Dom Casmurro", "autor": "Machado de Assis" }
```

## Estrutura

```
backend/                    funções Lambda, testes e serverless.yml
frontend/                   página (index.html, style.css, app.js, config.js)
.github/workflows/          esteira de publicação
```

## Como rodar os testes

É preciso ter o Java 21. Os testes usam um repositório em memória e não acessam a AWS.

```bash
cd backend
chmod +x mvnw      # só no Linux e no macOS
./mvnw test        # no Windows: mvnw.cmd test
```

## Como publicar

A cada push na `main`, o GitHub Actions roda os testes, gera o jar e publica o stage `dev` em `us-east-1`.

Para usar em outra conta:

1. Cadastre os Secrets `AWS_ACCESS_KEY_ID` e `AWS_SECRET_ACCESS_KEY` no repositório do GitHub.
2. Faça um push na `main` e copie o endereço da API do log do deploy.
3. Coloque esse endereço em `frontend/config.js`.
4. Importe o repositório na Vercel, com `frontend` como Root Directory e sem comando de build.
5. Em `backend/serverless.yml`, troque a origem do CORS pelo endereço da sua página e publique de novo.

## Segurança

- As funções compartilham um papel do IAM que permite apenas `PutItem` e `Scan`, e apenas na tabela de livros.
- O CORS libera somente a origem da página publicada.
- A API não tem autenticação. O CORS vale para navegadores e não impede chamadas diretas, então não guarde dados sensíveis nela.
