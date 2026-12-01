package dev.matheus.cadastroBolsistas.repository;

import dev.matheus.cadastroBolsistas.model.TipoUsuario;
import dev.matheus.cadastroBolsistas.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByPublicId(String publicId);

    Optional<Usuario> findByPublicIdAndAtivoTrue(String publicId);

    Optional<Usuario> findByEmailAndAtivoTrue(String email);

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    int countByTipoUsuarioAndAtivoTrue(TipoUsuario tipoUsuario);
}
