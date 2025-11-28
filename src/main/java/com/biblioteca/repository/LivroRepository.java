package com.biblioteca.repository;

import com.biblioteca.model.Livro;
import com.biblioteca.model.StatusLivro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LivroRepository extends JpaRepository<Livro, Long> {
    
    List<Livro> findByTituloContainingIgnoreCase(String titulo);
    
    List<Livro> findByAutorContainingIgnoreCase(String autor);
    
    List<Livro> findByCategoriaContainingIgnoreCase(String categoria);
    
    List<Livro> findByStatus(StatusLivro status);
    
    List<Livro> findByAnoPublicacao(Integer anoPublicacao);
    
    @Query("SELECT l FROM Livro l WHERE " +
           "LOWER(l.titulo) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "LOWER(l.autor) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "LOWER(l.categoria) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "LOWER(l.editora) LIKE LOWER(CONCAT('%', :termo, '%'))")
    List<Livro> buscarPorTermo(@Param("termo") String termo);
    
    long countByStatus(StatusLivro status);
}