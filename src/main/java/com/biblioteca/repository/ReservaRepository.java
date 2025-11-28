package com.biblioteca.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.biblioteca.model.Reserva;
import com.biblioteca.model.StatusReserva;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    
    List<Reserva> findByUsuarioId(Long usuarioId);
    
    List<Reserva> findByLivroId(Long livroId);
    
    List<Reserva> findByStatus(StatusReserva status);
    
    List<Reserva> findByStatusAndDataExpiracaoBefore(StatusReserva status, LocalDate data);
    
    @Query("SELECT r FROM Reserva r WHERE r.livro.id = :livroId AND r.status = 'ATIVA' ORDER BY r.dataCriacao ASC")
    List<Reserva> findReservasAtivasPorLivro(@Param("livroId") Long livroId);
    
    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.status = 'ATIVA'")
    long countReservasAtivas();
    
    Optional<Reserva> findByLivroIdAndUsuarioIdAndStatus(Long livroId, Long usuarioId, StatusReserva status);
    
    @Query("SELECT r FROM Reserva r WHERE r.dataExpiracao < :hoje AND r.status = 'ATIVA'")
    List<Reserva> findReservasExpiradas(@Param("hoje") LocalDate hoje);
    
    // Novo método para verificar se existem reservas para um livro
    @Query("SELECT COUNT(r) > 0 FROM Reserva r WHERE r.livro.id = :livroId AND r.status = 'ATIVA'")
    boolean existsReservasAtivasPorLivro(@Param("livroId") Long livroId);
}