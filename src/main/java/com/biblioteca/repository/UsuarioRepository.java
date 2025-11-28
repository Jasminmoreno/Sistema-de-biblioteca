package com.biblioteca.repository;

import com.biblioteca.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    Optional<Usuario> findByEmail(String email);
    
    List<Usuario> findByNomeContainingIgnoreCase(String nome);
    
    List<Usuario> findByAtivoTrue();
    
    List<Usuario> findByTipo(com.biblioteca.model.TipoUsuario tipo);
    
    @Query("SELECT u FROM Usuario u WHERE u.ativo = true AND " +
           "(LOWER(u.nome) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :termo, '%')))")
    List<Usuario> buscarUsuariosAtivosPorTermo(@Param("termo") String termo);
    
    boolean existsByEmail(String email);
    
    long countByAtivoTrue();
}