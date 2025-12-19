package ru.coursework.tvchanel.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.coursework.tvchanel.model.Expense;
import ru.coursework.tvchanel.repository.ExpenseRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public List<Expense> findBetween(LocalDate from, LocalDate to, Long channelId) {
        if (channelId != null) {
            return expenseRepository.findByDateBetweenAndChannelId(from, to, channelId);
        }
        return expenseRepository.findByDateBetween(from, to);
    }

    public Expense save(Expense expense) {
        return expenseRepository.save(expense);
    }

    public Optional<Expense> findById(Long id) {
        return expenseRepository.findById(id);
    }

    public void delete(Long id) {
        expenseRepository.deleteById(id);
    }

    @Transactional
    public void deleteByProgram(Long programId) {
        expenseRepository.deleteByProgramId(programId);
    }
}
