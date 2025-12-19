package ru.coursework.tvchanel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.coursework.tvchanel.model.Broadcast;

import java.time.LocalDate;
import java.util.List;

public interface BroadcastRepository extends JpaRepository<Broadcast, Long> {

    List<Broadcast> findByAirDateOrderByStartTime(LocalDate date);

    List<Broadcast> findByAirDateAndChannelIdOrderByStartTime(LocalDate date, Long channelId);

    List<Broadcast> findByAirDateBetweenOrderByAirDateAscStartTime(LocalDate from, LocalDate to);

    List<Broadcast> findByAirDateBetweenAndChannelIdOrderByAirDateAscStartTime(LocalDate from, LocalDate to, Long channelId);

    List<Broadcast> findByProgramId(Long programId);

    void deleteByProgramId(Long programId);
}
