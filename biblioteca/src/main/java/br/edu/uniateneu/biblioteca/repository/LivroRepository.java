package br.edu.uniateneu.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.uniateneu.biblioteca.model.Livro;

public interface LivroRepository extends JpaRepository<Livro, Long> {
}
