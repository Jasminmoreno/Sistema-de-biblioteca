package com.biblioteca.scheduler;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Reserva;
import com.biblioteca.model.StatusEmprestimo;
import com.biblioteca.model.StatusReserva;
import com.biblioteca.repository.EmprestimoRepository;
import com.biblioteca.repository.ReservaRepository;
import com.biblioteca.service.MultaService;
import com.biblioteca.service.NotificacaoService;

@Component
public class MultaScheduler {

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private MultaService multaService;

    @Autowired
    private NotificacaoService notificacaoService;

    /**
     * Calcula multas automaticamente todos os dias às 6h da manhã
     * Verifica empréstimos ativos com data de devolução prevista vencida
     */
    @Scheduled(cron = "0 0 6 * * ?") // Executa diariamente às 6h
    @Transactional
    public void calcularMultasAutomaticamente() {
        System.out.println("Iniciando cálculo automático de multas...");
        
        List<Emprestimo> emprestimosAtrasados = emprestimoRepository.findEmprestimosAtrasados(LocalDate.now());
        
        for (Emprestimo emprestimo : emprestimosAtrasados) {
            try {
                // Calcular dias de atraso
                long diasAtraso = java.time.temporal.ChronoUnit.DAYS.between(
                    emprestimo.getDataDevolucaoPrevista(), 
                    LocalDate.now()
                );
                
                // Calcular multa (R$ 2,00 por dia)
                double multaValor = diasAtraso * 2.0;
                emprestimo.setMulta(java.math.BigDecimal.valueOf(multaValor));
                emprestimo.setStatus(StatusEmprestimo.ATRASADO);
                
                // Registrar multa no sistema
                multaService.registrarMulta(emprestimo, java.math.BigDecimal.valueOf(multaValor), diasAtraso);
                
                // Salvar empréstimo atualizado
                emprestimoRepository.save(emprestimo);
                
                System.out.println("Multa calculada para empréstimo " + emprestimo.getId() + 
                                 ": " + diasAtraso + " dias de atraso, valor: R$ " + multaValor);
                
            } catch (Exception e) {
                System.err.println("Erro ao calcular multa para empréstimo " + emprestimo.getId() + ": " + e.getMessage());
            }
        }
        
        System.out.println("Cálculo de multas concluído. " + emprestimosAtrasados.size() + " empréstimos processados.");
    }

    /**
     * Verifica reservas expiradas todos os dias às 8h da manhã
     */
    @Scheduled(cron = "0 0 8 * * ?") // Executa diariamente às 8h
    @Transactional
    public void verificarReservasExpiradas() {
        System.out.println("Verificando reservas expiradas...");
        
        List<Reserva> reservasExpiradas = reservaRepository.findReservasExpiradas(LocalDate.now());
        
        for (Reserva reserva : reservasExpiradas) {
            try {
                reserva.setStatus(StatusReserva.EXPIRADA);
                reservaRepository.save(reserva);
                System.out.println("Reserva " + reserva.getId() + " expirada automaticamente.");
            } catch (Exception e) {
                System.err.println("Erro ao expirar reserva " + reserva.getId() + ": " + e.getMessage());
            }
        }
        
        System.out.println("Verificação de reservas expiradas concluída. " + 
                          reservasExpiradas.size() + " reservas processadas.");
    }
}