package com.biblioteca.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biblioteca.dto.LivroDTO;
import com.biblioteca.exeption.ResourceNotFoundException;
import com.biblioteca.model.Livro;
import com.biblioteca.model.StatusEmprestimo;
import com.biblioteca.model.StatusLivro;
import com.biblioteca.repository.EmprestimoRepository;
import com.biblioteca.repository.LivroRepository;
import com.biblioteca.repository.ReservaRepository;
import com.biblioteca.service.LivroService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/livros")
@CrossOrigin(origins = "http://localhost:8080")
public class LivroController {

    @Autowired
    private LivroService livroService;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @GetMapping
    public ResponseEntity<List<LivroDTO>> listarTodos() {
        List<LivroDTO> livros = livroService.listarTodos();
        return ResponseEntity.ok(livros);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LivroDTO> buscarPorId(@PathVariable Long id) {
        LivroDTO livro = livroService.buscarPorId(id);
        return ResponseEntity.ok(livro);
    }

    @PostMapping
    public ResponseEntity<LivroDTO> criarLivro(@Valid @RequestBody Livro livro) {
        LivroDTO novoLivro = livroService.criarLivro(livro);
        return ResponseEntity.ok(novoLivro);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LivroDTO> atualizarLivro(@PathVariable Long id, @Valid @RequestBody Livro livro) {
        LivroDTO livroAtualizado = livroService.atualizarLivro(id, livro);
        return ResponseEntity.ok(livroAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarLivro(@PathVariable Long id) {
        livroService.deletarLivro(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/disponiveis")
    public ResponseEntity<List<LivroDTO>> listarDisponiveis() {
        List<LivroDTO> livros = livroService.buscarDisponiveis();
        return ResponseEntity.ok(livros);
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<LivroDTO>> buscarLivros(@RequestParam String termo) {
        List<LivroDTO> livros = livroService.buscarPorTermo(termo);
        return ResponseEntity.ok(livros);
    }

    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<LivroDTO>> buscarPorCategoria(@PathVariable String categoria) {
        List<LivroDTO> livros = livroService.buscarPorCategoria(categoria);
        return ResponseEntity.ok(livros);
    }

    @GetMapping("/autor/{autor}")
    public ResponseEntity<List<LivroDTO>> buscarPorAutor(@PathVariable String autor) {
        List<LivroDTO> livros = livroService.buscarPorAutor(autor);
        return ResponseEntity.ok(livros);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<LivroDTO>> buscarPorStatus(@PathVariable StatusLivro status) {
        List<LivroDTO> livros = livroService.buscarPorStatus(status);
        return ResponseEntity.ok(livros);
    }

    @GetMapping("/estatisticas/total")
    public ResponseEntity<Long> contarTotalLivros() {
        Long total = livroService.contarTotalLivros();
        return ResponseEntity.ok(total);
    }

    @GetMapping("/estatisticas/disponiveis")
    public ResponseEntity<Long> contarLivrosDisponiveis() {
        Long total = livroService.contarLivrosDisponiveis();
        return ResponseEntity.ok(total);
    }

    // ENDPOINT DE TESTE PARA DEBUG
    @GetMapping("/{id}/teste-delete")
    public ResponseEntity<Map<String, Object>> testeDelecao(@PathVariable Long id) {
        try {
            Map<String, Object> resultado = new HashMap<>();
            
            // 1. Buscar livro
            Livro livro = livroRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Livro", "id", id));
            resultado.put("livro", livro.getTitulo());
            resultado.put("status", livro.getStatus().toString());
            
            // 2. Verificar empréstimos ativos
            boolean temEmprestimos = emprestimoRepository.existsByLivroIdAndStatus(id, StatusEmprestimo.ATIVO);
            resultado.put("temEmprestimosAtivos", temEmprestimos);
            
            // 3. Verificar reservas ativas  
            boolean temReservas = reservaRepository.existsReservasAtivasPorLivro(id);
            resultado.put("temReservasAtivas", temReservas);
            
            // 4. Pode deletar?
            boolean podeDeletar = livro.getStatus() != StatusLivro.EMPRESTADO && !temEmprestimos && !temReservas;
            resultado.put("podeDeletar", podeDeletar);
            
            return ResponseEntity.ok(resultado);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}