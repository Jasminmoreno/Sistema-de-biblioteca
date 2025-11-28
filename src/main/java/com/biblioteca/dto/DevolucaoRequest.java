package com.biblioteca.dto;

public class DevolucaoRequest {
    private Long emprestimoId;
    private String observacoes;
    
    // Construtores
    public DevolucaoRequest() {}
    
    public DevolucaoRequest(Long emprestimoId) {
        this.emprestimoId = emprestimoId;
    }
    
    public DevolucaoRequest(Long emprestimoId, String observacoes) {
        this.emprestimoId = emprestimoId;
        this.observacoes = observacoes;
    }
    
    // Getters e Setters
    public Long getEmprestimoId() { return emprestimoId; }
    public void setEmprestimoId(Long emprestimoId) { this.emprestimoId = emprestimoId; }
    
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
}