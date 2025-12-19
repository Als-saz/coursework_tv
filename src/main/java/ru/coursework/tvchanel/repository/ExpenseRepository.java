package ru.coursework.tvchanel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.coursework.tvchanel.model.Expense;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByDateBetween(LocalDate from, LocalDate to);

    List<Expense> findByDateBetweenAndChannelId(LocalDate from, LocalDate to, Long channelId);

    void deleteByProgramId(Long programId);
}
