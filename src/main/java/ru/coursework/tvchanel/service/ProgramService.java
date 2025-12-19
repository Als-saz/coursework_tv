package ru.coursework.tvchanel.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.coursework.tvchanel.model.Program;
import ru.coursework.tvchanel.model.Broadcast;
import ru.coursework.tvchanel.repository.ProgramRepository;
import ru.coursework.tvchanel.repository.BroadcastRepository;
import ru.coursework.tvchanel.repository.AdBlockRepository;
import ru.coursework.tvchanel.repository.ExpenseRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProgramService {

    private final ProgramRepository programRepository;
    private final BroadcastRepository broadcastRepository;
    private final AdBlockRepository adBlockRepository;
    private final ExpenseRepository expenseRepository;

    public ProgramService(ProgramRepository programRepository,
                          BroadcastRepository broadcastRepository,
                          AdBlockRepository adBlockRepository,
                          ExpenseRepository expenseRepository) {
        this.programRepository = programRepository;
        this.broadcastRepository = broadcastRepository;
        this.adBlockRepository = adBlockRepository;
        this.expenseRepository = expenseRepository;
    }

    public List<Program> findAll() {
        return programRepository.findAll(Sort.by("title").ascending());
    }

    public Optional<Program> findById(Long id) {
        return programRepository.findById(id);
    }

    public Program save(Program program) {
        return programRepository.save(program);
    }

    @Transactional
    public void delete(Long id) {
        List<Broadcast> broadcasts = broadcastRepository.findByProgramId(id);
        List<Long> broadcastIds = broadcasts.stream().map(Broadcast::getId).collect(Collectors.toList());
        if (!broadcastIds.isEmpty()) {
            adBlockRepository.deleteByBroadcastIdIn(broadcastIds);
            broadcastRepository.deleteAll(broadcasts);
        }
        expenseRepository.deleteByProgramId(id);
        programRepository.deleteById(id);
    }

    public List<Program> filter(Long categoryId, Long presenterId, String rating) {
        if (categoryId != null) {
            return programRepository.findByCategoryId(categoryId);
        }
        if (presenterId != null) {
            return programRepository.findByPresenterId(presenterId);
        }
        if (rating != null && !rating.isBlank()) {
            return programRepository.findByRatingIgnoreCaseContaining(rating);
        }
        return findAll();
    }
}
