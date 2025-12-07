package com.milinium.bodega.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.milinium.bodega.models.Usuario;
import java.util.Optional;


public interface UsuarioRepository extends JpaRepository<Usuario,Integer>{

    Optional<Usuario> findByUsername(String username);
}
