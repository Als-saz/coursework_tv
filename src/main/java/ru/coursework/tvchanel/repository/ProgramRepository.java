package ru.coursework.tvchanel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.coursework.tvchanel.model.Program;

import java.util.List;

public interface ProgramRepository extends JpaRepository<Program, Long> {

    List<Program> findByCategoryId(Long categoryId);

    List<Program> findByPresenterId(Long presenterId);

    List<Program> findByRatingIgnoreCaseContaining(String rating);
}
