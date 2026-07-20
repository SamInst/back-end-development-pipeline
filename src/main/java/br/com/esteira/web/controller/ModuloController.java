package br.com.esteira.web.controller;

import br.com.esteira.service.ModuloService;
import br.com.esteira.web.dto.request.ModuloRequest;
import br.com.esteira.web.dto.response.ModuloResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ModuloController {

    private final ModuloService moduloService;

    public ModuloController(ModuloService moduloService) {
        this.moduloService = moduloService;
    }

    @GetMapping("/projetos/{projetoId}/modulos")
    public List<ModuloResponse> listar(@PathVariable long projetoId) {
        return moduloService.listar(projetoId);
    }

    @PostMapping("/projetos/{projetoId}/modulos")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuloResponse criar(@PathVariable long projetoId, @Valid @RequestBody ModuloRequest req) {
        return moduloService.criar(projetoId, req);
    }

    @PutMapping("/modulos/{id}")
    public ModuloResponse atualizar(@PathVariable long id, @Valid @RequestBody ModuloRequest req) {
        return moduloService.atualizar(id, req);
    }

    @DeleteMapping("/modulos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable long id) {
        moduloService.excluir(id);
    }
}
