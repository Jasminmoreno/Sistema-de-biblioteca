package com.biblioteca.service;

import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Multa;
import com.biblioteca.model.StatusMulta;
import com.biblioteca.model.Usuario;
import com.biblioteca.repository.MultaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class MultaService {

    @Autowired
    private MultaRepository multaRepository;

    private static final BigDecimal VALOR_MULTA_POR_DIA = BigDecimal.valueOf(2.0); // R$ 2,00 por dia

    public BigDecimal calcularMulta(long diasAtraso) {
        return VALOR_MULTA_POR_DIA.multiply(BigDecimal.valueOf(diasAtraso));
    }

    public void registrarMulta(Emprestimo emprestimo, BigDecimal valor, long diasAtraso) {
        Multa multa = new Multa(
            emprestimo.getUsuario(),
            emprestimo,
            valor,
            LocalDate.now(),
            "Atraso na devolução: " + diasAtraso + " dias"
        );
        multaRepository.save(multa);
    }

    public boolean usuarioTemMultasPendentes(Long usuarioId) {
        List<Multa> multasPendentes = multaRepository.findByUsuarioIdAndStatus(usuarioId, StatusMulta.ATIVA);
        return !multasPendentes.isEmpty();
    }

    public BigDecimal calcularTotalMultasPendentes(Long usuarioId) {
        List<Multa> multasPendentes = multaRepository.findByUsuarioIdAndStatus(usuarioId, StatusMulta.ATIVA);
        return multasPendentes.stream()
                .map(Multa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void quitarMulta(Long multaId) {
        Multa multa = multaRepository.findById(multaId)
                .orElseThrow(() -> new RuntimeException("Multa não encontrada"));
        
        multa.setStatus(StatusMulta.PAGA);
        multa.setDataPagamento(LocalDate.now());
        multaRepository.save(multa);
    }

    public List<Multa> listarMultasPorUsuario(Long usuarioId) {
        return multaRepository.findByUsuarioId(usuarioId);
    }

    public List<Multa> listarMultasPendentes() {
        return multaRepository.findByStatus(StatusMulta.ATIVA);
    }

    public BigDecimal calcularTotalMultasPendentes() {
        List<Multa> multasPendentes = listarMultasPendentes();
        return multasPendentes.stream()
                .map(Multa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}