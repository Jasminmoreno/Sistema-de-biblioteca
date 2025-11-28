package com.biblioteca.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.StatusEmprestimo;

@Repository
public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {
    
    List<Emprestimo> findByUsuarioId(Long usuarioId);
    
    List<Emprestimo> findByLivroId(Long livroId);
    
    List<Emprestimo> findByStatus(StatusEmprestimo status);
    
    List<Emprestimo> findByStatusAndDataDevolucaoPrevistaBefore(
        StatusEmprestimo status, LocalDate data);
    
    List<Emprestimo> findByUsuarioIdAndStatus(Long usuarioId, StatusEmprestimo status);
    
    @Query("SELECT e FROM Emprestimo e WHERE e.usuario.id = :usuarioId AND e.status IN :statusList")
    List<Emprestimo> findByUsuarioIdAndStatusIn(
        @Param("usuarioId") Long usuarioId, 
        @Param("statusList") List<StatusEmprestimo> statusList);
    
    @Query("SELECT COUNT(e) FROM Emprestimo e WHERE e.status = :status")
    long countByStatus(@Param("status") StatusEmprestimo status);
    
    @Query("SELECT e FROM Emprestimo e WHERE e.dataDevolucaoPrevista < :data AND e.status = 'ATIVO'")
    List<Emprestimo> findEmprestimosAtrasados(@Param("data") LocalDate data);
    
    boolean existsByLivroIdAndStatus(Long livroId, StatusEmprestimo status);
}