package com.biblioteca.dto;

import com.biblioteca.model.StatusReserva;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ReservaDTO {
    private Long id;
    private Long livroId;
    private String livroTitulo;
    private String livroAutor;
    private Long usuarioId;
    private String usuarioNome;
    private String usuarioEmail;
    private LocalDate dataReserva;
    private LocalDate dataExpiracao;
    private StatusReserva status;
    private LocalDateTime dataCriacao;
    private Integer posicaoFila;
    
    // Construtores
    public ReservaDTO() {}
    
    public ReservaDTO(Long id, Long livroId, String livroTitulo, String livroAutor, 
                     Long usuarioId, String usuarioNome, String usuarioEmail,
                     LocalDate dataReserva, LocalDate dataExpiracao, 
                     StatusReserva status, LocalDateTime dataCriacao) {
        this.id = id;
        this.livroId = livroId;
        this.livroTitulo = livroTitulo;
        this.livroAutor = livroAutor;
        this.usuarioId = usuarioId;
        this.usuarioNome = usuarioNome;
        this.usuarioEmail = usuarioEmail;
        this.dataReserva = dataReserva;
        this.dataExpiracao = dataExpiracao;
        this.status = status;
        this.dataCriacao = dataCriacao;
    }
    
    // Construtor simplificado para listagem
    public ReservaDTO(Long id, String livroTitulo, String usuarioNome, 
                     LocalDate dataReserva, LocalDate dataExpiracao, StatusReserva status) {
        this.id = id;
        this.livroTitulo = livroTitulo;
        this.usuarioNome = usuarioNome;
        this.dataReserva = dataReserva;
        this.dataExpiracao = dataExpiracao;
        this.status = status;
    }
    
    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getLivroId() { return livroId; }
    public void setLivroId(Long livroId) { this.livroId = livroId; }
    
    public String getLivroTitulo() { return livroTitulo; }
    public void setLivroTitulo(String livroTitulo) { this.livroTitulo = livroTitulo; }
    
    public String getLivroAutor() { return livroAutor; }
    public void setLivroAutor(String livroAutor) { this.livroAutor = livroAutor; }
    
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    
    public String getUsuarioNome() { return usuarioNome; }
    public void setUsuarioNome(String usuarioNome) { this.usuarioNome = usuarioNome; }
    
    public String getUsuarioEmail() { return usuarioEmail; }
    public void setUsuarioEmail(String usuarioEmail) { this.usuarioEmail = usuarioEmail; }
    
    public LocalDate getDataReserva() { return dataReserva; }
    public void setDataReserva(LocalDate dataReserva) { this.dataReserva = dataReserva; }
    
    public LocalDate getDataExpiracao() { return dataExpiracao; }
    public void setDataExpiracao(LocalDate dataExpiracao) { this.dataExpiracao = dataExpiracao; }
    
    public StatusReserva getStatus() { return status; }
    public void setStatus(StatusReserva status) { this.status = status; }
    
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }
    
    public Integer getPosicaoFila() { return posicaoFila; }
    public void setPosicaoFila(Integer posicaoFila) { this.posicaoFila = posicaoFila; }
}