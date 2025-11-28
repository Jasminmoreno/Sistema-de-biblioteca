package com.biblioteca.scheduler;

import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.StatusEmprestimo;
import com.biblioteca.repository.EmprestimoRepository;
import com.biblioteca.service.NotificacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class NotificacaoScheduler {

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Autowired
    private NotificacaoService notificacaoService;

    /**
     * Envia notificações de atraso todos os dias às 9h da manhã
     */
    @Scheduled(cron = "0 0 9 * * ?") // Executa diariamente às 9h
    public void enviarNotificacoesAtraso() {
        System.out.println("Enviando notificações de atraso...");
        
        List<Emprestimo> emprestimosAtrasados = emprestimoRepository.findEmprestimosAtrasados(LocalDate.now());
        
        notificacaoService.processarNotificacoesAtrasos(emprestimosAtrasados);
        
        System.out.println("Notificações de atraso enviadas. " + 
                          emprestimosAtrasados.size() + " empréstimos notificados.");
    }

    /**
     * Envia notificações de prazo próximo todos os dias às 10h da manhã
     */
    @Scheduled(cron = "0 0 10 * * ?") // Executa diariamente às 10h
    public void enviarNotificacoesPrazoProximo() {
        System.out.println("Enviando notificações de prazo próximo...");
        
        List<Emprestimo> emprestimosAtivos = emprestimoRepository.findByStatus(StatusEmprestimo.ATIVO);
        
        // Filtrar apenas empréstimos com prazo de 2 dias ou menos
        List<Emprestimo> emprestimosPrazoProximo = emprestimosAtivos.stream()
                .filter(e -> {
                    long diasRestantes = java.time.temporal.ChronoUnit.DAYS.between(
                        LocalDate.now(), e.getDataDevolucaoPrevista());
                    return diasRestantes <= 2 && diasRestantes >= 0;
                })
                .collect(Collectors.toList());
        
        notificacaoService.processarNotificacoesPrazosProximos(emprestimosPrazoProximo);
        
        System.out.println("Notificações de prazo próximo enviadas. " + 
                          emprestimosPrazoProximo.size() + " empréstimos notificados.");
    }

    /**
     * Verifica e processa notificações gerais todos os dias às 11h
     */
    @Scheduled(cron = "0 0 11 * * ?") // Executa diariamente às 11h
    public void processarNotificacoesGerais() {
        System.out.println("Processando notificações gerais...");
        
        // Aqui podem ser adicionadas outras notificações automáticas
        // como notificação de reservas disponíveis, etc.
        
        System.out.println("Processamento de notificações gerais concluído.");
    }
}