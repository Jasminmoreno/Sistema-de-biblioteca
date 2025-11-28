package com.biblioteca.repository;

import com.biblioteca.model.Multa;
import com.biblioteca.model.StatusMulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MultaRepository extends JpaRepository<Multa, Long> {
    
    List<Multa> findByUsuarioId(Long usuarioId);
    
    List<Multa> findByUsuarioIdAndStatus(Long usuarioId, StatusMulta status);
    
    List<Multa> findByStatus(StatusMulta status);
    
    List<Multa> findByEmprestimoId(Long emprestimoId);
}