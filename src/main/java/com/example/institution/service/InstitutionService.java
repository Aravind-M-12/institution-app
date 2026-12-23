package com.example.institution.service;

import com.example.institution.dto.InstitutionDtos.CreateInstitutionRequest;
import com.example.institution.dto.InstitutionDtos.InstitutionResponse;
import com.example.institution.entity.Institution;
import com.example.institution.exception.ResourceNotFoundException;
import com.example.institution.repository.InstitutionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class InstitutionService {

    private final InstitutionRepository institutionRepository;

    public InstitutionService(InstitutionRepository institutionRepository) {
        this.institutionRepository = institutionRepository;
    }

    @Transactional
    public InstitutionResponse create(CreateInstitutionRequest request) {
        Institution institution = new Institution(request.name(), request.code());
        return InstitutionResponse.from(institutionRepository.save(institution));
    }

    public List<InstitutionResponse> findAll() {
        return institutionRepository.findAll().stream()
                .map(InstitutionResponse::from)
                .toList();
    }

    public InstitutionResponse findById(Long id) {
        return InstitutionResponse.from(getInstitutionOrThrow(id));
    }

    public Institution getInstitutionOrThrow(Long institutionId) {
        return institutionRepository.findById(institutionId)
                .orElseThrow(() -> new ResourceNotFoundException("Institution not found: " + institutionId));
    }
}
