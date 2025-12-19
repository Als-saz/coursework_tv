package ru.coursework.tvchanel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.coursework.tvchanel.model.AdBlock;

import java.util.List;

public interface AdBlockRepository extends JpaRepository<AdBlock, Long> {

    List<AdBlock> findByBroadcastId(Long broadcastId);

    void deleteByBroadcastId(Long broadcastId);

    void deleteByBroadcastIdIn(Iterable<Long> broadcastIds);
}
