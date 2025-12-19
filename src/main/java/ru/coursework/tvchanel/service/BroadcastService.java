package ru.coursework.tvchanel.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.coursework.tvchanel.model.Broadcast;
import ru.coursework.tvchanel.model.Program;
import ru.coursework.tvchanel.repository.BroadcastRepository;
import ru.coursework.tvchanel.repository.AdBlockRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.ArrayList;

@Service
public class BroadcastService {

    private final BroadcastRepository broadcastRepository;
    private final AdBlockRepository adBlockRepository;

    public BroadcastService(BroadcastRepository broadcastRepository, AdBlockRepository adBlockRepository) {
        this.broadcastRepository = broadcastRepository;
        this.adBlockRepository = adBlockRepository;
    }

    public List<Broadcast> getSchedule(LocalDate date, Long channelId) {
        if (channelId != null) {
            return broadcastRepository.findByAirDateAndChannelIdOrderByStartTime(date, channelId);
        }
        return broadcastRepository.findByAirDateOrderByStartTime(date);
    }

    public List<Broadcast> getScheduleRange(LocalDate from, LocalDate to, Long channelId) {
        if (from == null || to == null) {
            return List.of();
        }
        if (channelId != null) {
            return broadcastRepository.findByAirDateBetweenAndChannelIdOrderByAirDateAscStartTime(from, to, channelId);
        }
        return broadcastRepository.findByAirDateBetweenOrderByAirDateAscStartTime(from, to);
    }

    public Optional<Broadcast> findById(Long id) {
        return broadcastRepository.findById(id);
    }

    public List<Broadcast> findAll() {
        return broadcastRepository.findAll();
    }

    public List<Broadcast> findByProgram(Long programId) {
        return broadcastRepository.findByProgramId(programId);
    }

    public Broadcast save(Broadcast broadcast) {
        return broadcastRepository.save(broadcast);
    }

    @Transactional
    public void delete(Long id) {
        adBlockRepository.deleteByBroadcastId(id);
        broadcastRepository.deleteById(id);
    }

public boolean hasOverlap(LocalDate date, Long channelId, LocalTime startTime, int durationMinutes, Long ignoreId) {
        if (date == null || channelId == null || startTime == null) {
            return false;
        }
        List<Broadcast> sameDay = broadcastRepository.findByAirDateAndChannelIdOrderByStartTime(date, channelId);
        LocalTime newEnd = startTime.plusMinutes(durationMinutes);
        for (Broadcast existing : sameDay) {
            if (ignoreId != null && ignoreId.equals(existing.getId())) {
                continue;
            }
            Program program = existing.getProgram();
            int existingDuration = program != null && program.getDurationMinutes() != null
                    ? program.getDurationMinutes()
                    : 60;
            LocalTime existingStart = existing.getStartTime();
            LocalTime existingEnd = existingStart != null ? existingStart.plusMinutes(existingDuration) : null;
            if (existingStart == null || existingEnd == null) {
                continue;
            }
            boolean overlaps = startTime.isBefore(existingEnd) && existingStart.isBefore(newEnd);
            if (overlaps) {
                return true;
            }
        }
        return false;
    }

    @Transactional
    public RecurringResult createRecurring(LocalDate from, LocalDate to, Set<java.time.DayOfWeek> days,
                                           ru.coursework.tvchanel.model.Program program,
                                           ru.coursework.tvchanel.model.Channel channel,
                                           LocalTime startTime,
                                           boolean live,
                                           int durationMinutes) {
        if (from == null || to == null || startTime == null || program == null || channel == null) {
            return new RecurringResult(0, 0, 0);
        }
        if (days == null || days.isEmpty()) {
            days = Set.of(java.time.DayOfWeek.MONDAY, java.time.DayOfWeek.TUESDAY, java.time.DayOfWeek.WEDNESDAY,
                    java.time.DayOfWeek.THURSDAY, java.time.DayOfWeek.FRIDAY, java.time.DayOfWeek.SATURDAY, java.time.DayOfWeek.SUNDAY);
        }
        int created = 0;
        int skipped = 0;
        int conflicts = 0;
        List<Broadcast> batch = new ArrayList<>();
        LocalDate cursor = from;
        while (!cursor.isAfter(to)) {
            if (days.contains(cursor.getDayOfWeek())) {
                boolean overlap = hasOverlap(cursor, channel.getId(), startTime, durationMinutes, null);
                if (overlap) {
                    conflicts++;
                } else {
                    Broadcast b = new Broadcast();
                    b.setAirDate(cursor);
                    b.setStartTime(startTime);
                    b.setLive(live);
                    b.setProgram(program);
                    b.setChannel(channel);
                    batch.add(b);
                    created++;
                }
            } else {
                skipped++;
            }
            cursor = cursor.plusDays(1);
        }
        broadcastRepository.saveAll(batch);
        return new RecurringResult(created, skipped, conflicts);
    }

    public record RecurringResult(int created, int skipped, int conflicts) {
    }
}
