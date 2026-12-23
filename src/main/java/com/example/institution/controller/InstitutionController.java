package com.example.institution.controller;

import com.example.institution.dto.InstitutionDtos.CreateInstitutionRequest;
import com.example.institution.dto.InstitutionDtos.InstitutionResponse;
import com.example.institution.service.InstitutionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/institutions")
public class InstitutionController {

    private final InstitutionService institutionService;

    public InstitutionController(InstitutionService institutionService) {
        this.institutionService = institutionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InstitutionResponse create(@Valid @RequestBody CreateInstitutionRequest request) {
        return institutionService.create(request);
    }

    @GetMapping
    public List<InstitutionResponse> list() {
        return institutionService.findAll();
    }

    @GetMapping("/{id}")
    public InstitutionResponse getById(@PathVariable Long id) {
        return institutionService.findById(id);
    }
}
