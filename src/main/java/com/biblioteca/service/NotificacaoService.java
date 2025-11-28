package com.biblioteca.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;

import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Usuario;

@Service
public class NotificacaoService {

    public void notificarAtraso(Emprestimo emprestimo) {
        String mensagem = String.format(
            "Prezado %s, seu empréstimo do livro '%s' está atrasado. " +
            "Data de devolução: %s. Multa acumulada: R$ %.2f",
            emprestimo.getUsuario().getNome(),
            emprestimo.getLivro().getTitulo(),
            emprestimo.getDataDevolucaoPrevista(),
            emprestimo.getMulta()
        );
        
        enviarNotificacao(emprestimo.getUsuario(), "Atraso na Devolução", mensagem);
    }

    public void notificarPrazoProximo(Emprestimo emprestimo) {
        long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), emprestimo.getDataDevolucaoPrevista());
        
        if (diasRestantes <= 2) {
            String mensagem = String.format(
                "Prezado %s, o prazo para devolução do livro '%s' está próximo. " +
                "Data de devolução: %s. Dias restantes: %d",
                emprestimo.getUsuario().getNome(),
                emprestimo.getLivro().getTitulo(),
                emprestimo.getDataDevolucaoPrevista(),
                diasRestantes
            );
            
            enviarNotificacao(emprestimo.getUsuario(), "Prazo de Devolução Próximo", mensagem);
        }
    }

    public void notificarReservaDisponivel(Usuario usuario, String livroTitulo) {
        String mensagem = String.format(
            "Prezado %s, o livro '%s' que você reservou está agora disponível para empréstimo. " +
            "Você tem 24 horas para retirar o livro na biblioteca.",
            usuario.getNome(),
            livroTitulo
        );
        
        enviarNotificacao(usuario, "Livro Reservado Disponível", mensagem);
    }

    private void enviarNotificacao(Usuario usuario, String assunto, String mensagem) {
        // Implementação simulada - em produção integrar com serviço de email/SMS
        
        System.out.println("=== NOTIFICAÇÃO ===");
        System.out.println("Para: " + usuario.getEmail());
        System.out.println("Assunto: " + assunto);
        System.out.println("Mensagem: " + mensagem);
        System.out.println("===================");
        
        // Em produção, descomente e configure:
        // emailService.enviarEmail(usuario.getEmail(), assunto, mensagem);
    }

    public void processarNotificacoesAtrasos(List<Emprestimo> emprestimosAtrasados) {
        for (Emprestimo emprestimo : emprestimosAtrasados) {
            notificarAtraso(emprestimo);
        }
    }

    public void processarNotificacoesPrazosProximos(List<Emprestimo> emprestimosAtivos) {
        for (Emprestimo emprestimo : emprestimosAtivos) {
            notificarPrazoProximo(emprestimo);
        }
    }
}