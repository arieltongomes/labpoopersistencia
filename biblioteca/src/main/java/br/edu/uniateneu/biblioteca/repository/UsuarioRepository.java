
package br.edu.uniateneu.biblioteca.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.uniateneu.biblioteca.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

        Optional<Usuario> findByEmailIgnoreCase(String email);

        List<Usuario> findByAtivoTrue();
}