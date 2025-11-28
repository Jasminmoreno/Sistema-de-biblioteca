package com.biblioteca.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.biblioteca.dto.EmprestimoDTO;
import com.biblioteca.exeption.ResourceNotFoundException;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Livro;
import com.biblioteca.model.StatusEmprestimo;
import com.biblioteca.model.StatusLivro;
import com.biblioteca.model.Usuario;
import com.biblioteca.repository.EmprestimoRepository;
import com.biblioteca.repository.LivroRepository;
import com.biblioteca.repository.UsuarioRepository;

@Service
public class EmprestimoService {

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // REMOVIDA a injeção direta de ReservaService para evitar referência circular
    // @Autowired
    // private ReservaService reservaService;

    @Autowired
    private MultaService multaService;

    private static final int DIAS_EMPRESTIMO_PADRAO = 15;

    public List<EmprestimoDTO> listarTodos() {
        return emprestimoRepository.findAll().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public EmprestimoDTO buscarPorId(Long id) {
        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empréstimo", "id", id));
        return converterParaDTO(emprestimo);
    }

    @Transactional
    public EmprestimoDTO realizarEmprestimo(Long livroId, Long usuarioId, Integer diasEmprestimo) {
        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new ResourceNotFoundException("Livro", "id", livroId));
        
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", usuarioId));
        
        // Validar condições para empréstimo
        validarEmprestimo(livro, usuario);
        
        // Criar empréstimo
        LocalDate dataEmprestimo = LocalDate.now();
        LocalDate dataDevolucaoPrevista = dataEmprestimo.plusDays(
            diasEmprestimo != null ? diasEmprestimo : DIAS_EMPRESTIMO_PADRAO
        );
        
        Emprestimo emprestimo = new Emprestimo(livro, usuario, dataEmprestimo, dataDevolucaoPrevista);
        emprestimo.setStatus(StatusEmprestimo.ATIVO);
        
        // Atualizar status do livro
        livro.setStatus(StatusLivro.EMPRESTADO);
        livroRepository.save(livro);
        
        Emprestimo emprestimoSalvo = emprestimoRepository.save(emprestimo);
        
        // NOTA: A notificação de reservas foi removida para evitar referência circular
        // reservaService.notificarReservaConcluida(livroId);
        
        return converterParaDTO(emprestimoSalvo);
    }

    @Transactional
    public EmprestimoDTO registrarDevolucao(Long emprestimoId, String observacoes) {
        Emprestimo emprestimo = emprestimoRepository.findById(emprestimoId)
                .orElseThrow(() -> new ResourceNotFoundException("Empréstimo", "id", emprestimoId));
        
        // Validar se o empréstimo está ativo
        if (emprestimo.getStatus() != StatusEmprestimo.ATIVO) {
            throw new IllegalStateException("Este empréstimo já foi devolvido");
        }
        
        // Registrar devolução
        emprestimo.setDataDevolucaoReal(LocalDate.now());
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        
        // Liberar livro
        Livro livro = emprestimo.getLivro();
        livro.setStatus(StatusLivro.DISPONIVEL);
        livroRepository.save(livro);
        
        // Calcular multa se houver atraso
        if (emprestimo.getDataDevolucaoReal().isAfter(emprestimo.getDataDevolucaoPrevista())) {
            long diasAtraso = ChronoUnit.DAYS.between(
                emprestimo.getDataDevolucaoPrevista(), 
                emprestimo.getDataDevolucaoReal()
            );
            BigDecimal multa = multaService.calcularMulta(diasAtraso);
            emprestimo.setMulta(multa);
            
            // Registrar multa no sistema
            multaService.registrarMulta(emprestimo, multa, diasAtraso);
        }
        
        Emprestimo emprestimoSalvo = emprestimoRepository.save(emprestimo);
        
        return converterParaDTO(emprestimoSalvo);
    }

    public List<EmprestimoDTO> listarPorUsuario(Long usuarioId) {
        return emprestimoRepository.findByUsuarioId(usuarioId).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<EmprestimoDTO> listarPorLivro(Long livroId) {
        return emprestimoRepository.findByLivroId(livroId).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<EmprestimoDTO> listarPorStatus(StatusEmprestimo status) {
        return emprestimoRepository.findByStatus(status).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<EmprestimoDTO> listarAtivos() {
        return listarPorStatus(StatusEmprestimo.ATIVO);
    }

    public List<EmprestimoDTO> listarAtrasados() {
        return emprestimoRepository.findEmprestimosAtrasados(LocalDate.now()).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<EmprestimoDTO> listarAtivosPorUsuario(Long usuarioId) {
        return emprestimoRepository.findByUsuarioIdAndStatus(usuarioId, StatusEmprestimo.ATIVO).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public Long contarTotalEmprestimos() {
        return emprestimoRepository.count();
    }

    public Long contarEmprestimosAtivos() {
        return emprestimoRepository.countByStatus(StatusEmprestimo.ATIVO);
    }

    public Long contarEmprestimosAtrasados() {
        return (long) listarAtrasados().size();
    }

    @Transactional
    public EmprestimoDTO renovarEmprestimo(Long id) {
        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empréstimo", "id", id));
        
        // Validar renovação
        if (emprestimo.getStatus() != StatusEmprestimo.ATIVO) {
            throw new IllegalStateException("Apenas empréstimos ativos podem ser renovados");
        }
        
        if (emprestimo.getDataDevolucaoPrevista().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Não é possível renovar empréstimo em atraso");
        }
        
        // Renovar por mais 15 dias
        emprestimo.setDataDevolucaoPrevista(emprestimo.getDataDevolucaoPrevista().plusDays(15));
        Emprestimo emprestimoSalvo = emprestimoRepository.save(emprestimo);
        
        return converterParaDTO(emprestimoSalvo);
    }

    public boolean usuarioTemEmprestimosAtivos(Long usuarioId) {
        List<Emprestimo> emprestimosAtivos = emprestimoRepository.findByUsuarioIdAndStatus(usuarioId, StatusEmprestimo.ATIVO);
        return !emprestimosAtivos.isEmpty();
    }

    private void validarEmprestimo(Livro livro, Usuario usuario) {
        // Verificar se livro está disponível
        if (livro.getStatus() != StatusLivro.DISPONIVEL) {
            throw new IllegalStateException("Livro não está disponível para empréstimo");
        }
        
        // Verificar se usuário está ativo
        if (!usuario.isAtivo()) {
            throw new IllegalStateException("Usuário não está ativo no sistema");
        }
        
        // Verificar se usuário tem multas pendentes
        if (multaService.usuarioTemMultasPendentes(usuario.getId())) {
            throw new IllegalStateException("Usuário possui multas pendentes");
        }
        
        // Verificar limite de empréstimos do usuário
        long emprestimosAtivos = emprestimoRepository.findByUsuarioIdAndStatus(usuario.getId(), StatusEmprestimo.ATIVO).size();
        if (emprestimosAtivos >= 3) { // Limite de 3 empréstimos por usuário
            throw new IllegalStateException("Usuário atingiu o limite de empréstimos simultâneos");
        }
    }

    private EmprestimoDTO converterParaDTO(Emprestimo emprestimo) {
        Integer diasAtraso = null;
        if (emprestimo.getStatus() == StatusEmprestimo.ATIVO && 
            emprestimo.getDataDevolucaoPrevista().isBefore(LocalDate.now())) {
            diasAtraso = (int) ChronoUnit.DAYS.between(
                emprestimo.getDataDevolucaoPrevista(), 
                LocalDate.now()
            );
        }
        
        return new EmprestimoDTO(
            emprestimo.getId(),
            emprestimo.getLivro().getId(),
            emprestimo.getLivro().getTitulo(),
            emprestimo.getLivro().getAutor(),
            emprestimo.getUsuario().getId(),
            emprestimo.getUsuario().getNome(),
            emprestimo.getUsuario().getEmail(),
            emprestimo.getDataEmprestimo(),
            emprestimo.getDataDevolucaoPrevista(),
            emprestimo.getDataDevolucaoReal(),
            emprestimo.getStatus(),
            emprestimo.getMulta(),
            diasAtraso
        );
    }
}