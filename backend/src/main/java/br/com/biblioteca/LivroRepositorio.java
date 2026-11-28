package br.com.biblioteca;

import java.util.List;

public interface LivroRepositorio {

    void salvar(Livro livro);

    List<Livro> listar();
}
