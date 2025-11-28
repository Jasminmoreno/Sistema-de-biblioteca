package com.biblioteca.controller;

import com.biblioteca.dto.ReservaDTO;
import com.biblioteca.dto.ReservaRequest;
import com.biblioteca.model.StatusReserva;
import com.biblioteca.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@CrossOrigin(origins = "http://localhost:8080")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @GetMapping
    public ResponseEntity<List<ReservaDTO>> listarTodos() {
        List<ReservaDTO> reservas = reservaService.listarTodos();
        return ResponseEntity.ok(reservas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaDTO> buscarPorId(@PathVariable Long id) {
        ReservaDTO reserva = reservaService.buscarPorId(id);
        return ResponseEntity.ok(reserva);
    }

    @PostMapping
    public ResponseEntity<ReservaDTO> criarReserva(@Valid @RequestBody ReservaRequest request) {
        ReservaDTO reserva = reservaService.criarReserva(request.getLivroId(), request.getUsuarioId());
        return ResponseEntity.ok(reserva);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarReserva(@PathVariable Long id) {
        reservaService.cancelarReserva(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<ReservaDTO>> listarPorUsuario(@PathVariable Long usuarioId) {
        List<ReservaDTO> reservas = reservaService.listarPorUsuario(usuarioId);
        return ResponseEntity.ok(reservas);
    }

    @GetMapping("/livro/{livroId}")
    public ResponseEntity<List<ReservaDTO>> listarPorLivro(@PathVariable Long livroId) {
        List<ReservaDTO> reservas = reservaService.listarPorLivro(livroId);
        return ResponseEntity.ok(reservas);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ReservaDTO>> listarPorStatus(@PathVariable StatusReserva status) {
        List<ReservaDTO> reservas = reservaService.listarPorStatus(status);
        return ResponseEntity.ok(reservas);
    }

    @GetMapping("/ativas")
    public ResponseEntity<List<ReservaDTO>> listarAtivas() {
        List<ReservaDTO> reservas = reservaService.listarAtivas();
        return ResponseEntity.ok(reservas);
    }

    @GetMapping("/usuario/{usuarioId}/ativas")
    public ResponseEntity<List<ReservaDTO>> listarAtivasPorUsuario(@PathVariable Long usuarioId) {
        List<ReservaDTO> reservas = reservaService.listarAtivasPorUsuario(usuarioId);
        return ResponseEntity.ok(reservas);
    }

    @GetMapping("/livro/{livroId}/fila")
    public ResponseEntity<List<ReservaDTO>> obterFilaReserva(@PathVariable Long livroId) {
        List<ReservaDTO> reservas = reservaService.obterFilaReserva(livroId);
        return ResponseEntity.ok(reservas);
    }

    @GetMapping("/estatisticas/total")
    public ResponseEntity<Long> contarTotalReservas() {
        Long total = reservaService.contarTotalReservas();
        return ResponseEntity.ok(total);
    }

    @GetMapping("/estatisticas/ativas")
    public ResponseEntity<Long> contarReservasAtivas() {
        Long total = reservaService.contarReservasAtivas();
        return ResponseEntity.ok(total);
    }

    @PostMapping("/{id}/concluir")
    public ResponseEntity<ReservaDTO> concluirReserva(@PathVariable Long id) {
        ReservaDTO reserva = reservaService.concluirReserva(id);
        return ResponseEntity.ok(reserva);
    }
}