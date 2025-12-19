package ru.coursework.tvchanel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.coursework.tvchanel.model.Presenter;

public interface PresenterRepository extends JpaRepository<Presenter, Long> {
}
