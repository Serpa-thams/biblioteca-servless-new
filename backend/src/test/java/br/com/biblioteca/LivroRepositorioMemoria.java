package br.com.biblioteca;

import java.util.ArrayList;
import java.util.List;

/** Repositório só para os testes: guarda os livros numa lista. */
class LivroRepositorioMemoria implements LivroRepositorio {

    final List<Livro> livros = new ArrayList<>();

    @Override
    public void salvar(Livro livro) {
        livros.add(livro);
    }

    @Override
    public List<Livro> listar() {
        return new ArrayList<>(livros);
    }
}
