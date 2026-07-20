package br.com.esteira.web.dto.response;

import java.time.LocalDate;
import java.util.List;

/** Delivery metrics derived from tarefa_historico. */
public record MetricasResponse(
        List<CycleTimeEtapa> cycleTimePorEtapa,
        Double leadTimeMedioHoras,
        List<ThroughputSemana> throughputSemanal,
        int tarefasBloqueadas,
        AcuraciaEstimativa acuracia
) {

    /** Average time a task spends in a given stage (cycle time). */
    public record CycleTimeEtapa(Long etapaId, String etapaNome, Double horasMedia) {}

    /** Tasks reaching an is_final stage in a given ISO week. */
    public record ThroughputSemana(LocalDate semana, int concluidas) {}

    /** horas_gastas vs estimativa_horas, over tasks that have both. */
    public record AcuraciaEstimativa(
            int amostra,
            Double horasEstimadasTotal,
            Double horasGastasTotal,
            Double razaoMediaGastoEstimado
    ) {}
}
