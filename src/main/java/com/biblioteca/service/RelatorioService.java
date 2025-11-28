package com.biblioteca.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biblioteca.dto.RelatorioDTO;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.StatusEmprestimo;
import com.biblioteca.repository.EmprestimoRepository;
import com.biblioteca.repository.LivroRepository;
import com.biblioteca.repository.ReservaRepository;
import com.biblioteca.repository.UsuarioRepository;

@Service
public class RelatorioService {

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private MultaService multaService;

    public RelatorioDTO gerarRelatorioEstatisticas() {
        RelatorioDTO relatorio = new RelatorioDTO();
        
        // Estatísticas básicas
        relatorio.setTotalLivros(livroRepository.count());
        relatorio.setTotalUsuarios(usuarioRepository.countByAtivoTrue());
        relatorio.setTotalEmprestimosAtivos(emprestimoRepository.countByStatus(StatusEmprestimo.ATIVO));
        relatorio.setTotalReservasAtivas(reservaRepository.countReservasAtivas());
        relatorio.setTotalEmprestimosAtrasados((long) emprestimoRepository.findEmprestimosAtrasados(LocalDate.now()).size());
        
        // Estatísticas financeiras
        relatorio.setTotalMultasPendentes(multaService.calcularTotalMultasPendentes());
        relatorio.setTotalMultasPagas(BigDecimal.ZERO); // Implementar se tiver histórico de multas pagas
        
        return relatorio;
    }

    public RelatorioDTO gerarRelatorioEmprestimosPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        RelatorioDTO relatorio = new RelatorioDTO();
        
        // Emprestimos por dia no período
        Map<LocalDate, Long> emprestimosPorDia = emprestimoRepository.findAll().stream()
                .filter(e -> !e.getDataEmprestimo().isBefore(dataInicio) && !e.getDataEmprestimo().isAfter(dataFim))
                .collect(Collectors.groupingBy(
                    Emprestimo::getDataEmprestimo,
                    Collectors.counting()
                ));
        
        relatorio.setEmprestimosPorDia(emprestimosPorDia);
        return relatorio;
    }

    public RelatorioDTO gerarRelatorioLivrosPopulares(Integer limite) {
        RelatorioDTO relatorio = new RelatorioDTO();
        
        // Livros mais emprestados
        Map<String, Long> livrosMaisEmprestados = emprestimoRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                    e -> e.getLivro().getTitulo(),
                    Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limite)
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    Map.Entry::getValue
                ));
        
        // Categorias mais populares
        Map<String, Long> categoriasMaisPopulares = emprestimoRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                    e -> e.getLivro().getCategoria(),
                    Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limite)
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    Map.Entry::getValue
                ));
        
        relatorio.setLivrosMaisEmprestados(livrosMaisEmprestados);
        relatorio.setCategoriasMaisPopulares(categoriasMaisPopulares);
        
        return relatorio;
    }

    public RelatorioDTO gerarRelatorioUsuariosAtivos(Integer limite) {
        RelatorioDTO relatorio = new RelatorioDTO();
        
        // Usuários mais ativos (com mais empréstimos)
        Map<String, Long> usuariosMaisAtivos = emprestimoRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                    e -> e.getUsuario().getNome(),
                    Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limite)
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    Map.Entry::getValue
                ));
        
        relatorio.setUsuariosMaisAtivos(usuariosMaisAtivos);
        return relatorio;
    }

    public RelatorioDTO gerarRelatorioMultas() {
        RelatorioDTO relatorio = new RelatorioDTO();
        
        BigDecimal totalMultasPendentes = multaService.calcularTotalMultasPendentes();
        relatorio.setTotalMultasPendentes(totalMultasPendentes);
        
        return relatorio;
    }

    public RelatorioDTO gerarRelatorioCategoriasPopulares() {
        return gerarRelatorioLivrosPopulares(10);
    }

    public RelatorioDTO gerarDadosDashboard() {
        RelatorioDTO relatorio = gerarRelatorioEstatisticas();
        
        // Adicionar dados específicos do dashboard
        Map<String, Long> livrosPopulares = gerarRelatorioLivrosPopulares(5).getLivrosMaisEmprestados();
        Map<String, Long> usuariosAtivos = gerarRelatorioUsuariosAtivos(5).getUsuariosMaisAtivos();
        
        relatorio.setLivrosMaisEmprestados(livrosPopulares);
        relatorio.setUsuariosMaisAtivos(usuariosAtivos);
        
        return relatorio;
    }

    public List<Map<String, Object>> gerarRelatorioEmprestimosMensal(int ano) {
        // Implementação para relatório mensal detalhado
        return emprestimoRepository.findAll().stream()
                .filter(e -> e.getDataEmprestimo().getYear() == ano)
                .collect(Collectors.groupingBy(
                    e -> e.getDataEmprestimo().getMonth().toString(),
                    Collectors.counting()
                ))
                .entrySet().stream()
                .map(entry -> Map.<String, Object>of(
                    "mes", entry.getKey(),
                    "quantidade", entry.getValue()
                ))
                .collect(Collectors.toList());
    }
}