package com.biblioteca.controller;

import com.biblioteca.dto.EmprestimoDTO;
import com.biblioteca.dto.EmprestimoRequest;
import com.biblioteca.dto.DevolucaoRequest;
import com.biblioteca.model.StatusEmprestimo;
import com.biblioteca.service.EmprestimoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/emprestimos")
@CrossOrigin(origins = "http://localhost:8080")
public class EmprestimoController {

    @Autowired
    private EmprestimoService emprestimoService;

    @GetMapping
    public ResponseEntity<List<EmprestimoDTO>> listarTodos() {
        List<EmprestimoDTO> emprestimos = emprestimoService.listarTodos();
        return ResponseEntity.ok(emprestimos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmprestimoDTO> buscarPorId(@PathVariable Long id) {
        EmprestimoDTO emprestimo = emprestimoService.buscarPorId(id);
        return ResponseEntity.ok(emprestimo);
    }

    @PostMapping("/emprestar")
    public ResponseEntity<EmprestimoDTO> realizarEmprestimo(@Valid @RequestBody EmprestimoRequest request) {
        EmprestimoDTO emprestimo = emprestimoService.realizarEmprestimo(
            request.getLivroId(), 
            request.getUsuarioId(),
            request.getDiasEmprestimo() != null ? request.getDiasEmprestimo() : 15
        );
        return ResponseEntity.ok(emprestimo);
    }

    @PostMapping("/devolver")
    public ResponseEntity<EmprestimoDTO> registrarDevolucao(@Valid @RequestBody DevolucaoRequest request) {
        EmprestimoDTO emprestimo = emprestimoService.registrarDevolucao(
            request.getEmprestimoId(),
            request.getObservacoes()
        );
        return ResponseEntity.ok(emprestimo);
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<EmprestimoDTO>> listarPorUsuario(@PathVariable Long usuarioId) {
        List<EmprestimoDTO> emprestimos = emprestimoService.listarPorUsuario(usuarioId);
        return ResponseEntity.ok(emprestimos);
    }

    @GetMapping("/livro/{livroId}")
    public ResponseEntity<List<EmprestimoDTO>> listarPorLivro(@PathVariable Long livroId) {
        List<EmprestimoDTO> emprestimos = emprestimoService.listarPorLivro(livroId);
        return ResponseEntity.ok(emprestimos);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<EmprestimoDTO>> listarPorStatus(@PathVariable StatusEmprestimo status) {
        List<EmprestimoDTO> emprestimos = emprestimoService.listarPorStatus(status);
        return ResponseEntity.ok(emprestimos);
    }

    @GetMapping("/ativos")
    public ResponseEntity<List<EmprestimoDTO>> listarAtivos() {
        List<EmprestimoDTO> emprestimos = emprestimoService.listarAtivos();
        return ResponseEntity.ok(emprestimos);
    }

    @GetMapping("/atrasados")
    public ResponseEntity<List<EmprestimoDTO>> listarAtrasados() {
        List<EmprestimoDTO> emprestimos = emprestimoService.listarAtrasados();
        return ResponseEntity.ok(emprestimos);
    }

    @GetMapping("/usuario/{usuarioId}/ativos")
    public ResponseEntity<List<EmprestimoDTO>> listarAtivosPorUsuario(@PathVariable Long usuarioId) {
        List<EmprestimoDTO> emprestimos = emprestimoService.listarAtivosPorUsuario(usuarioId);
        return ResponseEntity.ok(emprestimos);
    }

    @GetMapping("/estatisticas/total")
    public ResponseEntity<Long> contarTotalEmprestimos() {
        Long total = emprestimoService.contarTotalEmprestimos();
        return ResponseEntity.ok(total);
    }

    @GetMapping("/estatisticas/ativos")
    public ResponseEntity<Long> contarEmprestimosAtivos() {
        Long total = emprestimoService.contarEmprestimosAtivos();
        return ResponseEntity.ok(total);
    }

    @GetMapping("/estatisticas/atrasados")
    public ResponseEntity<Long> contarEmprestimosAtrasados() {
        Long total = emprestimoService.contarEmprestimosAtrasados();
        return ResponseEntity.ok(total);
    }

    @PatchMapping("/{id}/renovar")
    public ResponseEntity<EmprestimoDTO> renovarEmprestimo(@PathVariable Long id) {
        EmprestimoDTO emprestimo = emprestimoService.renovarEmprestimo(id);
        return ResponseEntity.ok(emprestimo);
    }
}