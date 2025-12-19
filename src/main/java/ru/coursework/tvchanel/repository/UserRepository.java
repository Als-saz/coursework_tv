package ru.coursework.tvchanel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.coursework.tvchanel.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
}
