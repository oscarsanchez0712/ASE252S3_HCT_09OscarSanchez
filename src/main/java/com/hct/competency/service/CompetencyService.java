package com.hct.competency.service;

import com.hct.competency.dto.CompetencyRequest;
import com.hct.competency.dto.CompetencyResponse;
import com.hct.competency.exception.DuplicateResourceException;
import com.hct.competency.exception.InvalidOperationException;
import com.hct.competency.exception.ResourceNotFoundException;
import com.hct.competency.model.Competency;
import com.hct.competency.repository.CompetencyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CompetencyService {

    private final CompetencyRepository repository;

    public CompetencyService(CompetencyRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CompetencyResponse create(CompetencyRequest request) {
        String code = request.code().trim();
        if (repository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("A competency with code '" + code + "' already exists");
        }
        Competency competency = new Competency();
        apply(competency, request);
        return CompetencyResponse.from(repository.save(competency));
    }

    @Transactional
    public CompetencyResponse update(Long id, CompetencyRequest request) {
        Competency competency = findActive(id);
        String code = request.code().trim();
        if (repository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new DuplicateResourceException("A competency with code '" + code + "' already exists");
        }
        apply(competency, request);
        return CompetencyResponse.from(repository.save(competency));
    }

    @Transactional(readOnly = true)
    public CompetencyResponse getById(Long id) {
        return CompetencyResponse.from(findActive(id));
    }

    @Transactional(readOnly = true)
    public List<CompetencyResponse> findAllActive() {
        return repository.findByDeletedFalseOrderByIdAsc().stream().map(CompetencyResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CompetencyResponse> findAllDeleted() {
        return repository.findByDeletedTrueOrderByIdAsc().stream().map(CompetencyResponse::from).toList();
    }

    /** Soft delete: the row stays in the database and can be restored later. */
    @Transactional
    public CompetencyResponse softDelete(Long id) {
        Competency competency = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competency " + id + " not found"));
        if (competency.isDeleted()) {
            throw new InvalidOperationException("Competency " + id + " is already deleted");
        }
        competency.setDeleted(true);
        competency.setDeletedAt(LocalDateTime.now());
        return CompetencyResponse.from(repository.save(competency));
    }

    @Transactional
    public CompetencyResponse restore(Long id) {
        Competency competency = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competency " + id + " not found"));
        if (!competency.isDeleted()) {
            throw new InvalidOperationException("Competency " + id + " is not deleted, nothing to restore");
        }
        competency.setDeleted(false);
        competency.setDeletedAt(null);
        return CompetencyResponse.from(repository.save(competency));
    }

    private Competency findActive(Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active competency " + id + " not found"));
    }

    private void apply(Competency competency, CompetencyRequest request) {
        competency.setCode(request.code().trim());
        competency.setName(request.name().trim());
        competency.setDescription(request.description() == null ? null : request.description().trim());
        competency.setArea(request.area().trim());
        competency.setLevel(request.level());
    }
}
