package br.com.esteira.service;

import br.com.esteira.domain.repository.MetricasQueryRepository;
import br.com.esteira.domain.repository.ProjetoRepository;
import br.com.esteira.exception.EntityNotFoundException;
import br.com.esteira.web.dto.response.MetricasResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MetricasService {

    private final ProjetoRepository projetoRepository;
    private final MetricasQueryRepository metricasRepository;

    public MetricasService(ProjetoRepository projetoRepository,
                           MetricasQueryRepository metricasRepository) {
        this.projetoRepository = projetoRepository;
        this.metricasRepository = metricasRepository;
    }

    @Transactional(readOnly = true)
    public MetricasResponse calcular(long projetoId) {
        if (projetoRepository.findById(projetoId).isEmpty()) {
            throw EntityNotFoundException.of("Projeto", projetoId);
        }
        return new MetricasResponse(
                metricasRepository.cycleTimePorEtapa(projetoId),
                metricasRepository.leadTimeMedioHoras(projetoId),
                metricasRepository.throughputSemanal(projetoId),
                metricasRepository.tarefasBloqueadas(projetoId),
                metricasRepository.acuracia(projetoId));
    }
}
