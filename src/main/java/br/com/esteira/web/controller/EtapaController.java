package br.com.esteira.web.controller;

import br.com.esteira.service.EtapaService;
import br.com.esteira.web.dto.request.EtapaReorderRequest;
import br.com.esteira.web.dto.request.EtapaRequest;
import br.com.esteira.web.dto.response.EtapaResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class EtapaController {

    private final EtapaService etapaService;

    public EtapaController(EtapaService etapaService) {
        this.etapaService = etapaService;
    }

    @GetMapping("/projetos/{projetoId}/etapas")
    public List<EtapaResponse> listar(@PathVariable long projetoId) {
        return etapaService.listar(projetoId);
    }

    @PostMapping("/projetos/{projetoId}/etapas")
    @ResponseStatus(HttpStatus.CREATED)
    public EtapaResponse criar(@PathVariable long projetoId, @Valid @RequestBody EtapaRequest req) {
        return etapaService.criar(projetoId, req);
    }

    @PatchMapping("/projetos/{projetoId}/etapas/ordem")
    public List<EtapaResponse> reordenar(@PathVariable long projetoId,
                                         @Valid @RequestBody EtapaReorderRequest req) {
        return etapaService.reordenar(projetoId, req);
    }

    @PutMapping("/etapas/{id}")
    public EtapaResponse atualizar(@PathVariable long id, @Valid @RequestBody EtapaRequest req) {
        return etapaService.atualizar(id, req);
    }

    @DeleteMapping("/etapas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable long id, @RequestParam(required = false) Long migrarPara) {
        etapaService.excluir(id, migrarPara);
    }
}
