package br.com.esteira.web.controller;

import br.com.esteira.service.ChecklistService;
import br.com.esteira.service.ComentarioService;
import br.com.esteira.service.TarefaService;
import br.com.esteira.web.dto.request.BloqueioRequest;
import br.com.esteira.web.dto.request.ChecklistItemRequest;
import br.com.esteira.web.dto.request.ComentarioRequest;
import br.com.esteira.web.dto.request.MoverTarefaRequest;
import br.com.esteira.web.dto.request.TarefaCreateRequest;
import br.com.esteira.web.dto.request.TarefaReorderRequest;
import br.com.esteira.web.dto.request.TarefaUpdateRequest;
import br.com.esteira.web.dto.response.ChecklistItemResponse;
import br.com.esteira.web.dto.response.ComentarioResponse;
import br.com.esteira.web.dto.response.TarefaDetailResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class TarefaController {

    private final TarefaService tarefaService;
    private final ComentarioService comentarioService;
    private final ChecklistService checklistService;

    public TarefaController(TarefaService tarefaService,
                            ComentarioService comentarioService,
                            ChecklistService checklistService) {
        this.tarefaService = tarefaService;
        this.comentarioService = comentarioService;
        this.checklistService = checklistService;
    }

    @PostMapping("/projetos/{projetoId}/tarefas")
    @ResponseStatus(HttpStatus.CREATED)
    public TarefaDetailResponse criar(@PathVariable long projetoId, @Valid @RequestBody TarefaCreateRequest req) {
        return tarefaService.criar(projetoId, req);
    }

    @GetMapping("/tarefas/{id}")
    public TarefaDetailResponse buscar(@PathVariable long id) {
        return tarefaService.buscar(id);
    }

    @PutMapping("/tarefas/{id}")
    public TarefaDetailResponse atualizar(@PathVariable long id, @Valid @RequestBody TarefaUpdateRequest req) {
        return tarefaService.atualizar(id, req);
    }

    @DeleteMapping("/tarefas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable long id) {
        tarefaService.excluir(id);
    }

    @PatchMapping("/tarefas/{id}/mover")
    public TarefaDetailResponse mover(@PathVariable long id, @Valid @RequestBody MoverTarefaRequest req) {
        return tarefaService.mover(id, req);
    }

    @PatchMapping("/tarefas/{id}/bloqueio")
    public TarefaDetailResponse bloqueio(@PathVariable long id, @Valid @RequestBody BloqueioRequest req) {
        return tarefaService.alterarBloqueio(id, req);
    }

    @PatchMapping("/tarefas/{id}/ordem")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reordenar(@PathVariable long id, @Valid @RequestBody TarefaReorderRequest req) {
        tarefaService.reordenar(id, req);
    }

    @PostMapping("/tarefas/{id}/comentarios")
    @ResponseStatus(HttpStatus.CREATED)
    public ComentarioResponse comentar(@PathVariable long id, @Valid @RequestBody ComentarioRequest req) {
        return comentarioService.adicionar(id, req);
    }

    @PostMapping("/tarefas/{id}/checklist")
    @ResponseStatus(HttpStatus.CREATED)
    public ChecklistItemResponse adicionarChecklist(@PathVariable long id, @Valid @RequestBody ChecklistItemRequest req) {
        return checklistService.adicionar(id, req);
    }
}
