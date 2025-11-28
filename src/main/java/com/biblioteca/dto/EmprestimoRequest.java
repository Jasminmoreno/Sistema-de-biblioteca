package com.biblioteca.dto;

public class EmprestimoRequest {
    private Long livroId;
    private Long usuarioId;
    private Integer diasEmprestimo; // Opcional, padrão 15 dias
    
    // Construtores
    public EmprestimoRequest() {}
    
    public EmprestimoRequest(Long livroId, Long usuarioId) {
        this.livroId = livroId;
        this.usuarioId = usuarioId;
        this.diasEmprestimo = 15; // Valor padrão
    }
    
    public EmprestimoRequest(Long livroId, Long usuarioId, Integer diasEmprestimo) {
        this.livroId = livroId;
        this.usuarioId = usuarioId;
        this.diasEmprestimo = diasEmprestimo;
    }
    
    // Getters e Setters
    public Long getLivroId() { return livroId; }
    public void setLivroId(Long livroId) { this.livroId = livroId; }
    
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    
    public Integer getDiasEmprestimo() { return diasEmprestimo; }
    public void setDiasEmprestimo(Integer diasEmprestimo) { this.diasEmprestimo = diasEmprestimo; }
}