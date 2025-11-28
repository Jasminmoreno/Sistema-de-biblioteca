package com.biblioteca.dto;

public class ReservaRequest {
    private Long livroId;
    private Long usuarioId;
    
    // Construtores
    public ReservaRequest() {}
    
    public ReservaRequest(Long livroId, Long usuarioId) {
        this.livroId = livroId;
        this.usuarioId = usuarioId;
    }
    
    // Getters e Setters
    public Long getLivroId() { return livroId; }
    public void setLivroId(Long livroId) { this.livroId = livroId; }
    
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
}