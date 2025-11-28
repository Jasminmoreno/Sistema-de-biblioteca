package com.biblioteca.controller;

import com.biblioteca.dto.RelatorioDTO;
import com.biblioteca.service.RelatorioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/relatorios")
@CrossOrigin(origins = "http://localhost:8080")
public class RelatorioController {

    @Autowired
    private RelatorioService relatorioService;

    @GetMapping("/estatisticas")
    public ResponseEntity<RelatorioDTO> obterEstatisticas() {
        RelatorioDTO relatorio = relatorioService.gerarRelatorioEstatisticas();
        return ResponseEntity.ok(relatorio);
    }

    @GetMapping("/emprestimos/periodo")
    public ResponseEntity<RelatorioDTO> obterEmprestimosPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        RelatorioDTO relatorio = relatorioService.gerarRelatorioEmprestimosPorPeriodo(dataInicio, dataFim);
        return ResponseEntity.ok(relatorio);
    }

    @GetMapping("/livros/populares")
    public ResponseEntity<RelatorioDTO> obterLivrosMaisEmprestados(
            @RequestParam(defaultValue = "10") Integer limite) {
        RelatorioDTO relatorio = relatorioService.gerarRelatorioLivrosPopulares(limite);
        return ResponseEntity.ok(relatorio);
    }

    @GetMapping("/usuarios/ativos")
    public ResponseEntity<RelatorioDTO> obterUsuariosMaisAtivos(
            @RequestParam(defaultValue = "10") Integer limite) {
        RelatorioDTO relatorio = relatorioService.gerarRelatorioUsuariosAtivos(limite);
        return ResponseEntity.ok(relatorio);
    }

    @GetMapping("/multas")
    public ResponseEntity<RelatorioDTO> obterRelatorioMultas() {
        RelatorioDTO relatorio = relatorioService.gerarRelatorioMultas();
        return ResponseEntity.ok(relatorio);
    }

    @GetMapping("/categorias/populares")
    public ResponseEntity<RelatorioDTO> obterCategoriasMaisPopulares() {
        RelatorioDTO relatorio = relatorioService.gerarRelatorioCategoriasPopulares();
        return ResponseEntity.ok(relatorio);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<RelatorioDTO> obterDadosDashboard() {
        RelatorioDTO relatorio = relatorioService.gerarDadosDashboard();
        return ResponseEntity.ok(relatorio);
    }
}