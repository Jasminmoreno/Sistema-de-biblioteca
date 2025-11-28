package com.biblioteca.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.biblioteca.dto.ReservaDTO;
import com.biblioteca.exeption.ResourceNotFoundException;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Reserva;
import com.biblioteca.model.StatusLivro;
import com.biblioteca.model.StatusReserva;
import com.biblioteca.model.Usuario;
import com.biblioteca.repository.LivroRepository;
import com.biblioteca.repository.ReservaRepository;
import com.biblioteca.repository.UsuarioRepository;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // REMOVIDA a injeção direta de EmprestimoService para evitar referência circular
    // @Autowired
    // private EmprestimoService emprestimoService;

    private static final int DIAS_VALIDADE_RESERVA = 3;

    public List<ReservaDTO> listarTodos() {
        return reservaRepository.findAll().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public ReservaDTO buscarPorId(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));
        return converterParaDTO(reserva);
    }

    @Transactional
    public ReservaDTO criarReserva(Long livroId, Long usuarioId) {
        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new ResourceNotFoundException("Livro", "id", livroId));
        
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", usuarioId));
        
        // Validar condições para reserva
        validarReserva(livro, usuario);
        
        // Criar reserva
        LocalDate dataReserva = LocalDate.now();
        LocalDate dataExpiracao = dataReserva.plusDays(DIAS_VALIDADE_RESERVA);
        
        Reserva reserva = new Reserva(livro, usuario, dataReserva, dataExpiracao);
        reserva.setStatus(StatusReserva.ATIVA);
        
        // Atualizar status do livro se estiver disponível
        if (livro.getStatus() == StatusLivro.DISPONIVEL) {
            livro.setStatus(StatusLivro.RESERVADO);
            livroRepository.save(livro);
        }
        
        Reserva reservaSalva = reservaRepository.save(reserva);
        return converterParaDTO(reservaSalva);
    }

    @Transactional
    public void cancelarReserva(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));
        
        if (reserva.getStatus() != StatusReserva.ATIVA) {
            throw new IllegalStateException("Apenas reservas ativas podem ser canceladas");
        }
        
        reserva.setStatus(StatusReserva.CANCELADA);
        reservaRepository.save(reserva);
        
        // Verificar se é a única reserva ativa para o livro
        List<Reserva> reservasAtivas = reservaRepository.findReservasAtivasPorLivro(reserva.getLivro().getId());
        if (reservasAtivas.isEmpty()) {
            // Liberar livro para disponível
            Livro livro = reserva.getLivro();
            livro.setStatus(StatusLivro.DISPONIVEL);
            livroRepository.save(livro);
        }
    }

    public List<ReservaDTO> listarPorUsuario(Long usuarioId) {
        return reservaRepository.findByUsuarioId(usuarioId).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<ReservaDTO> listarPorLivro(Long livroId) {
        return reservaRepository.findByLivroId(livroId).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<ReservaDTO> listarPorStatus(StatusReserva status) {
        return reservaRepository.findByStatus(status).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<ReservaDTO> listarAtivas() {
        return listarPorStatus(StatusReserva.ATIVA);
    }

    public List<ReservaDTO> listarAtivasPorUsuario(Long usuarioId) {
        return reservaRepository.findByUsuarioId(usuarioId).stream()
                .filter(reserva -> reserva.getStatus() == StatusReserva.ATIVA)
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<ReservaDTO> obterFilaReserva(Long livroId) {
        List<Reserva> reservas = reservaRepository.findReservasAtivasPorLivro(livroId);
        
        return reservas.stream()
                .map(reserva -> {
                    ReservaDTO dto = converterParaDTO(reserva);
                    // Calcular posição na fila
                    int posicao = reservas.indexOf(reserva) + 1;
                    dto.setPosicaoFila(posicao);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public Long contarTotalReservas() {
        return reservaRepository.count();
    }

    public Long contarReservasAtivas() {
        return reservaRepository.countReservasAtivas();
    }

    @Transactional
    public ReservaDTO concluirReserva(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));
        
        if (reserva.getStatus() != StatusReserva.ATIVA) {
            throw new IllegalStateException("Apenas reservas ativas podem ser concluídas");
        }
        
        reserva.setStatus(StatusReserva.CONCLUIDA);
        Reserva reservaSalva = reservaRepository.save(reserva);
        
        // NOTA: O empréstimo automático foi removido para evitar referência circular
        // O empréstimo deve ser feito manualmente pelo usuário
        System.out.println("Reserva " + id + " concluída. Realize o empréstimo manualmente para o usuário: " + reserva.getUsuario().getNome());
        
        return converterParaDTO(reservaSalva);
    }

    public void notificarReservaConcluida(Long livroId) {
        List<Reserva> reservasAtivas = reservaRepository.findReservasAtivasPorLivro(livroId);
        if (!reservasAtivas.isEmpty()) {
            // Aqui você implementaria o envio de notificação
            // Por exemplo: emailService.enviarNotificacaoReserva(reservasAtivas.get(0));
            System.out.println("Notificação: Livro " + livroId + " disponível para reserva ativa");
        }
    }

    private void validarReserva(Livro livro, Usuario usuario) {
        // Verificar se usuário está ativo
        if (!usuario.isAtivo()) {
            throw new IllegalStateException("Usuário não está ativo no sistema");
        }
        
        // Verificar se livro já está reservado pelo mesmo usuário
        reservaRepository.findByLivroIdAndUsuarioIdAndStatus(livro.getId(), usuario.getId(), StatusReserva.ATIVA)
                .ifPresent(reserva -> {
                    throw new IllegalStateException("Usuário já possui uma reserva ativa para este livro");
                });
        
        // Verificar limite de reservas do usuário
        long reservasAtivas = reservaRepository.findByUsuarioId(usuario.getId()).stream()
                .filter(r -> r.getStatus() == StatusReserva.ATIVA)
                .count();
        if (reservasAtivas >= 2) { // Limite de 2 reservas por usuário
            throw new IllegalStateException("Usuário atingiu o limite de reservas simultâneas");
        }
    }

    private ReservaDTO converterParaDTO(Reserva reserva) {
        return new ReservaDTO(
            reserva.getId(),
            reserva.getLivro().getId(),
            reserva.getLivro().getTitulo(),
            reserva.getLivro().getAutor(),
            reserva.getUsuario().getId(),
            reserva.getUsuario().getNome(),
            reserva.getUsuario().getEmail(),
            reserva.getDataReserva(),
            reserva.getDataExpiracao(),
            reserva.getStatus(),
            reserva.getDataCriacao()
        );
    }
}