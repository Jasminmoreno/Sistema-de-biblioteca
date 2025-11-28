package com.biblioteca.dto;

import com.biblioteca.model.StatusEmprestimo;
import java.math.BigDecimal;
import java.time.LocalDate;

public class EmprestimoDTO {
    private Long id;
    private Long livroId;
    private String livroTitulo;
    private String livroAutor;
    private Long usuarioId;
    private String usuarioNome;
    private String usuarioEmail;
    private LocalDate dataEmprestimo;
    private LocalDate dataDevolucaoPrevista;
    private LocalDate dataDevolucaoReal;
    private StatusEmprestimo status;
    private BigDecimal multa;
    private Integer diasAtraso;
    
    // Construtores
    public EmprestimoDTO() {}
    
    // Construtor completo
    public EmprestimoDTO(Long id, Long livroId, String livroTitulo, String livroAutor, 
                        Long usuarioId, String usuarioNome, String usuarioEmail,
                        LocalDate dataEmprestimo, LocalDate dataDevolucaoPrevista, 
                        LocalDate dataDevolucaoReal, StatusEmprestimo status, 
                        BigDecimal multa, Integer diasAtraso) {
        this.id = id;
        this.livroId = livroId;
        this.livroTitulo = livroTitulo;
        this.livroAutor = livroAutor;
        this.usuarioId = usuarioId;
        this.usuarioNome = usuarioNome;
        this.usuarioEmail = usuarioEmail;
        this.dataEmprestimo = dataEmprestimo;
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
        this.dataDevolucaoReal = dataDevolucaoReal;
        this.status = status;
        this.multa = multa;
        this.diasAtraso = diasAtraso;
    }
    
    // Construtor simplificado
    public EmprestimoDTO(Long id, String livroTitulo, String usuarioNome, 
                        LocalDate dataEmprestimo, LocalDate dataDevolucaoPrevista, 
                        StatusEmprestimo status) {
        this.id = id;
        this.livroTitulo = livroTitulo;
        this.usuarioNome = usuarioNome;
        this.dataEmprestimo = dataEmprestimo;
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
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
    
    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public void setDataEmprestimo(LocalDate dataEmprestimo) { this.dataEmprestimo = dataEmprestimo; }
    
    public LocalDate getDataDevolucaoPrevista() { return dataDevolucaoPrevista; }
    public void setDataDevolucaoPrevista(LocalDate dataDevolucaoPrevista) { this.dataDevolucaoPrevista = dataDevolucaoPrevista; }
    
    public LocalDate getDataDevolucaoReal() { return dataDevolucaoReal; }
    public void setDataDevolucaoReal(LocalDate dataDevolucaoReal) { this.dataDevolucaoReal = dataDevolucaoReal; }
    
    public StatusEmprestimo getStatus() { return status; }
    public void setStatus(StatusEmprestimo status) { this.status = status; }
    
    public BigDecimal getMulta() { return multa; }
    public void setMulta(BigDecimal multa) { this.multa = multa; }
    
    public Integer getDiasAtraso() { return diasAtraso; }
    public void setDiasAtraso(Integer diasAtraso) { this.diasAtraso = diasAtraso; }
}