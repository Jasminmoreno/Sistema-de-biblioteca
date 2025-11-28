package com.biblioteca.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public class RelatorioDTO {
    
    // Estatísticas gerais
    private Long totalLivros;
    private Long totalUsuarios;
    private Long totalEmprestimosAtivos;
    private Long totalReservasAtivas;
    private Long totalEmprestimosAtrasados;
    
    // Estatísticas financeiras
    private BigDecimal totalMultasPendentes;
    private BigDecimal totalMultasPagas;
    
    // Livros mais populares
    private Map<String, Long> livrosMaisEmprestados;
    private Map<String, Long> categoriasMaisPopulares;
    
    // Emprestimos por período
    private Map<LocalDate, Long> emprestimosPorDia;
    private Map<String, Long> emprestimosPorMes;
    
    // Usuários mais ativos
    private Map<String, Long> usuariosMaisAtivos;
    
    // Construtores
    public RelatorioDTO() {}
    
    public RelatorioDTO(Long totalLivros, Long totalUsuarios, Long totalEmprestimosAtivos, 
                       Long totalReservasAtivas, Long totalEmprestimosAtrasados,
                       BigDecimal totalMultasPendentes, BigDecimal totalMultasPagas) {
        this.totalLivros = totalLivros;
        this.totalUsuarios = totalUsuarios;
        this.totalEmprestimosAtivos = totalEmprestimosAtivos;
        this.totalReservasAtivas = totalReservasAtivas;
        this.totalEmprestimosAtrasados = totalEmprestimosAtrasados;
        this.totalMultasPendentes = totalMultasPendentes;
        this.totalMultasPagas = totalMultasPagas;
    }
    
    // Getters e Setters
    public Long getTotalLivros() { return totalLivros; }
    public void setTotalLivros(Long totalLivros) { this.totalLivros = totalLivros; }
    
    public Long getTotalUsuarios() { return totalUsuarios; }
    public void setTotalUsuarios(Long totalUsuarios) { this.totalUsuarios = totalUsuarios; }
    
    public Long getTotalEmprestimosAtivos() { return totalEmprestimosAtivos; }
    public void setTotalEmprestimosAtivos(Long totalEmprestimosAtivos) { this.totalEmprestimosAtivos = totalEmprestimosAtivos; }
    
    public Long getTotalReservasAtivas() { return totalReservasAtivas; }
    public void setTotalReservasAtivas(Long totalReservasAtivas) { this.totalReservasAtivas = totalReservasAtivas; }
    
    public Long getTotalEmprestimosAtrasados() { return totalEmprestimosAtrasados; }
    public void setTotalEmprestimosAtrasados(Long totalEmprestimosAtrasados) { this.totalEmprestimosAtrasados = totalEmprestimosAtrasados; }
    
    public BigDecimal getTotalMultasPendentes() { return totalMultasPendentes; }
    public void setTotalMultasPendentes(BigDecimal totalMultasPendentes) { this.totalMultasPendentes = totalMultasPendentes; }
    
    public BigDecimal getTotalMultasPagas() { return totalMultasPagas; }
    public void setTotalMultasPagas(BigDecimal totalMultasPagas) { this.totalMultasPagas = totalMultasPagas; }
    
    public Map<String, Long> getLivrosMaisEmprestados() { return livrosMaisEmprestados; }
    public void setLivrosMaisEmprestados(Map<String, Long> livrosMaisEmprestados) { this.livrosMaisEmprestados = livrosMaisEmprestados; }
    
    public Map<String, Long> getCategoriasMaisPopulares() { return categoriasMaisPopulares; }
    public void setCategoriasMaisPopulares(Map<String, Long> categoriasMaisPopulares) { this.categoriasMaisPopulares = categoriasMaisPopulares; }
    
    public Map<LocalDate, Long> getEmprestimosPorDia() { return emprestimosPorDia; }
    public void setEmprestimosPorDia(Map<LocalDate, Long> emprestimosPorDia) { this.emprestimosPorDia = emprestimosPorDia; }
    
    public Map<String, Long> getEmprestimosPorMes() { return emprestimosPorMes; }
    public void setEmprestimosPorMes(Map<String, Long> emprestimosPorMes) { this.emprestimosPorMes = emprestimosPorMes; }
    
    public Map<String, Long> getUsuariosMaisAtivos() { return usuariosMaisAtivos; }
    public void setUsuariosMaisAtivos(Map<String, Long> usuariosMaisAtivos) { this.usuariosMaisAtivos = usuariosMaisAtivos; }
}