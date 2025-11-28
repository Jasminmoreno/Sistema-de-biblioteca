package com.biblioteca.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.biblioteca.dto.LivroDTO;
import com.biblioteca.exeption.ResourceNotFoundException;
import com.biblioteca.model.Emprestimo;  // ADICIONE ESTA IMPORTACAO
import com.biblioteca.model.Livro;
import com.biblioteca.model.Reserva;     // ADICIONE ESTA IMPORTACAO
import com.biblioteca.model.StatusEmprestimo;
import com.biblioteca.model.StatusLivro;
import com.biblioteca.repository.EmprestimoRepository;
import com.biblioteca.repository.LivroRepository;
import com.biblioteca.repository.ReservaRepository;

@Service
public class LivroService {

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    public List<LivroDTO> listarTodos() {
        return livroRepository.findAll().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public LivroDTO buscarPorId(Long id) {
        Livro livro = livroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livro", "id", id));
        return converterParaDTO(livro);
    }

    public LivroDTO criarLivro(Livro livro) {
        validarLivro(livro);
        Livro livroSalvo = livroRepository.save(livro);
        return converterParaDTO(livroSalvo);
    }

    public LivroDTO atualizarLivro(Long id, Livro livroAtualizado) {
        Livro livroExistente = livroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livro", "id", id));
        
        livroExistente.setTitulo(livroAtualizado.getTitulo());
        livroExistente.setAutor(livroAtualizado.getAutor());
        livroExistente.setIsbn(livroAtualizado.getIsbn());
        livroExistente.setEditora(livroAtualizado.getEditora());
        livroExistente.setAnoPublicacao(livroAtualizado.getAnoPublicacao());
        livroExistente.setCategoria(livroAtualizado.getCategoria());
        
        Livro livroSalvo = livroRepository.save(livroExistente);
        return converterParaDTO(livroSalvo);
    }

    @Transactional
    public void deletarLivro(Long id) {
        try {
            System.out.println("=== INICIANDO DELETAR LIVRO ID: " + id + " ===");
            
            // Passo 1: Buscar livro
            System.out.println("1. Buscando livro...");
            Livro livro = livroRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Livro", "id", id));
            System.out.println("   Livro encontrado: " + livro.getTitulo() + " | Status: " + livro.getStatus());
            
            // Passo 2: Verificar status do livro
            System.out.println("2. Verificando status do livro...");
            if (livro.getStatus() == StatusLivro.EMPRESTADO) {
                System.out.println("   ERRO: Livro está emprestado");
                throw new IllegalStateException("Não é possível deletar um livro que está emprestado");
            }
            System.out.println("   Status OK - livro não está emprestado");
            
            // Passo 3: Verificar empréstimos ativos
            System.out.println("3. Verificando empréstimos ativos...");
            boolean temEmprestimosAtivos = false;
            try {
                temEmprestimosAtivos = emprestimoRepository.existsByLivroIdAndStatus(id, StatusEmprestimo.ATIVO);
                System.out.println("   Método existsByLivroIdAndStatus retornou: " + temEmprestimosAtivos);
            } catch (Exception e) {
                System.out.println("   ERRO no existsByLivroIdAndStatus: " + e.getMessage());
                e.printStackTrace();
                // Fallback
                List<Emprestimo> emprestimos = emprestimoRepository.findByLivroId(id);
                temEmprestimosAtivos = emprestimos.stream()
                        .anyMatch(emp -> emp.getStatus() == StatusEmprestimo.ATIVO);
                System.out.println("   Fallback retornou: " + temEmprestimosAtivos);
            }
            
            if (temEmprestimosAtivos) {
                System.out.println("   ERRO: Livro tem empréstimos ativos");
                throw new IllegalStateException("Não é possível deletar um livro com empréstimos ativos");
            }
            System.out.println("   Empréstimos OK - sem empréstimos ativos");
            
            // Passo 4: Verificar reservas ativas
            System.out.println("4. Verificando reservas ativas...");
            boolean temReservasAtivas = false;
            try {
                temReservasAtivas = reservaRepository.existsReservasAtivasPorLivro(id);
                System.out.println("   Método existsReservasAtivasPorLivro retornou: " + temReservasAtivas);
            } catch (Exception e) {
                System.out.println("   ERRO no existsReservasAtivasPorLivro: " + e.getMessage());
                e.printStackTrace();
                // Fallback
                List<Reserva> reservasAtivas = reservaRepository.findReservasAtivasPorLivro(id);
                temReservasAtivas = !reservasAtivas.isEmpty();
                System.out.println("   Fallback retornou: " + temReservasAtivas);
            }
            
            if (temReservasAtivas) {
                System.out.println("   ERRO: Livro tem reservas ativas");
                throw new IllegalStateException("Não é possível deletar um livro com reservas ativas");
            }
            System.out.println("   Reservas OK - sem reservas ativas");
            
            // Passo 5: Deletar livro
            System.out.println("5. Deletando livro...");
            livroRepository.delete(livro);
            System.out.println("=== LIVRO DELETADO COM SUCESSO ===");
            
        } catch (IllegalStateException | ResourceNotFoundException e) {
            System.out.println("=== ERRO DE NEGÓCIO: " + e.getMessage() + " ===");
            throw e;
        } catch (Exception e) {
            System.out.println("=== ERRO INESPERADO: " + e.getMessage() + " ===");
            e.printStackTrace();
            throw new RuntimeException("Erro ao deletar livro: " + e.getMessage(), e);
        }
    }

    public List<LivroDTO> buscarDisponiveis() {
        return livroRepository.findByStatus(StatusLivro.DISPONIVEL).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<LivroDTO> buscarPorTermo(String termo) {
        return livroRepository.buscarPorTermo(termo).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<LivroDTO> buscarPorCategoria(String categoria) {
        return livroRepository.findByCategoriaContainingIgnoreCase(categoria).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<LivroDTO> buscarPorAutor(String autor) {
        return livroRepository.findByAutorContainingIgnoreCase(autor).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<LivroDTO> buscarPorStatus(StatusLivro status) {
        return livroRepository.findByStatus(status).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public Long contarTotalLivros() {
        return livroRepository.count();
    }

    public Long contarLivrosDisponiveis() {
        return livroRepository.countByStatus(StatusLivro.DISPONIVEL);
    }

    public void atualizarStatus(Long livroId, StatusLivro status) {
        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new ResourceNotFoundException("Livro", "id", livroId));
        livro.setStatus(status);
        livroRepository.save(livro);
    }

    private void validarLivro(Livro livro) {
        if (livro.getTitulo() == null || livro.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("Título do livro é obrigatório");
        }
        if (livro.getAutor() == null || livro.getAutor().trim().isEmpty()) {
            throw new IllegalArgumentException("Autor do livro é obrigatório");
        }
    }

    private LivroDTO converterParaDTO(Livro livro) {
        return new LivroDTO(
            livro.getId(),
            livro.getTitulo(),
            livro.getAutor(),
            livro.getIsbn(),
            livro.getEditora(),
            livro.getAnoPublicacao(),
            livro.getCategoria(),
            livro.getStatus(),
            livro.getDataCadastro()
        );
    }
}