package ru.coursework.tvchanel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.coursework.tvchanel.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
