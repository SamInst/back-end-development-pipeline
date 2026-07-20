package br.com.esteira.web.controller;

import br.com.esteira.domain.enums.StatusProjeto;
import br.com.esteira.service.BoardService;
import br.com.esteira.service.MetricasService;
import br.com.esteira.service.ProjetoService;
import br.com.esteira.web.dto.request.ProjetoRequest;
import br.com.esteira.web.dto.response.BoardResponse;
import br.com.esteira.web.dto.response.MetricasResponse;
import br.com.esteira.web.dto.response.ProjetoResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projetos")
public class ProjetoController {

    private final ProjetoService projetoService;
    private final BoardService boardService;
    private final MetricasService metricasService;

    public ProjetoController(ProjetoService projetoService,
                             BoardService boardService,
                             MetricasService metricasService) {
        this.projetoService = projetoService;
        this.boardService = boardService;
        this.metricasService = metricasService;
    }

    @GetMapping
    public List<ProjetoResponse> listar(@RequestParam(required = false) StatusProjeto status) {
        return projetoService.listar(status);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjetoResponse criar(@Valid @RequestBody ProjetoRequest req) {
        return projetoService.criar(req);
    }

    @GetMapping("/{id}")
    public ProjetoResponse buscar(@PathVariable long id) {
        return projetoService.buscar(id);
    }

    @PutMapping("/{id}")
    public ProjetoResponse atualizar(@PathVariable long id, @Valid @RequestBody ProjetoRequest req) {
        return projetoService.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable long id) {
        projetoService.excluir(id);
    }

    @GetMapping("/{id}/board")
    public BoardResponse board(@PathVariable long id) {
        return boardService.montar(id);
    }

    @GetMapping("/{id}/metricas")
    public MetricasResponse metricas(@PathVariable long id) {
        return metricasService.calcular(id);
    }
}
