package br.com.despesas.repositorio;

import br.com.despesas.entidade.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepositorio extends JpaRepository<Usuario,Long> {

    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
}
