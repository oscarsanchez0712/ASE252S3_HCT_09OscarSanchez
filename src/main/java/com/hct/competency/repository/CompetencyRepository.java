package com.hct.competency.repository;

import com.hct.competency.model.Competency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompetencyRepository extends JpaRepository<Competency, Long> {

    List<Competency> findByDeletedFalseOrderByIdAsc();

    List<Competency> findByDeletedTrueOrderByIdAsc();

    Optional<Competency> findByIdAndDeletedFalse(Long id);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);
}
