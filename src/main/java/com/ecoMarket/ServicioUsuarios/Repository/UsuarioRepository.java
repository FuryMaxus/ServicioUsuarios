package com.ecoMarket.ServicioUsuarios.Repository;

import com.ecoMarket.ServicioUsuarios.Model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    void deleteByEmail(String email);
    boolean existsByEmail(String email);
}
