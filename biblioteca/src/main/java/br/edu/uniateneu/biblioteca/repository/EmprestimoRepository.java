package br.edu.uniateneu.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.uniateneu.biblioteca.model.Emprestimo;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {
}
