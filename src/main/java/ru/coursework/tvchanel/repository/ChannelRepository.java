package ru.coursework.tvchanel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.coursework.tvchanel.model.Channel;

public interface ChannelRepository extends JpaRepository<Channel, Long> {
}
