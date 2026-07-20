package br.com.esteira.web.controller;

import br.com.esteira.service.ChecklistService;
import br.com.esteira.web.dto.request.ChecklistToggleRequest;
import br.com.esteira.web.dto.response.ChecklistItemResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/checklist")
public class ChecklistController {

    private final ChecklistService checklistService;

    public ChecklistController(ChecklistService checklistService) {
        this.checklistService = checklistService;
    }

    @PatchMapping("/{id}")
    public ChecklistItemResponse alternar(@PathVariable long id, @Valid @RequestBody ChecklistToggleRequest req) {
        return checklistService.alternar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable long id) {
        checklistService.excluir(id);
    }
}
