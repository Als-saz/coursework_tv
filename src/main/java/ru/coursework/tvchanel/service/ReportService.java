package ru.coursework.tvchanel.service;

import org.springframework.stereotype.Service;
import ru.coursework.tvchanel.model.AdBlock;
import ru.coursework.tvchanel.model.Broadcast;
import ru.coursework.tvchanel.model.Program;
import ru.coursework.tvchanel.repository.AdBlockRepository;
import ru.coursework.tvchanel.repository.BroadcastRepository;
import ru.coursework.tvchanel.repository.ProgramRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final ProgramRepository programRepository;
    private final BroadcastRepository broadcastRepository;
    private final AdBlockRepository adBlockRepository;

    public ReportService(ProgramRepository programRepository, BroadcastRepository broadcastRepository, AdBlockRepository adBlockRepository) {
        this.programRepository = programRepository;
        this.broadcastRepository = broadcastRepository;
        this.adBlockRepository = adBlockRepository;
    }

    public ReportSnapshot buildSnapshot() {
        List<Program> programs = programRepository.findAll();
        List<Broadcast> broadcasts = broadcastRepository.findAll();
        List<AdBlock> ads = adBlockRepository.findAll();

        BigDecimal revenue = ads.stream()
                .map(ad -> ad.getRevenue() == null ? BigDecimal.ZERO : ad.getRevenue())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Long> broadcastsByCategory = broadcasts.stream()
                .filter(b -> b.getProgram() != null && b.getProgram().getCategory() != null)
                .collect(Collectors.groupingBy(
                        b -> b.getProgram().getCategory().getName(),
                        Collectors.counting()
                ));

        Map<String, Long> programsByPresenter = programs.stream()
                .filter(p -> p.getPresenter() != null)
                .collect(Collectors.groupingBy(
                        p -> p.getPresenter().getFullName(),
                        Collectors.counting()
                ));

        long totalViewers = broadcasts.stream()
                .map(Broadcast::getViewers)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .sum();
        long viewersCount = broadcasts.stream()
                .map(Broadcast::getViewers)
                .filter(Objects::nonNull)
                .count();
        long avgViewers = viewersCount > 0 ? Math.round((double) totalViewers / viewersCount) : 0;

        List<AudienceRow> topBroadcasts = broadcasts.stream()
                .filter(b -> b.getViewers() != null)
                .sorted(Comparator.comparing(Broadcast::getViewers).reversed())
                .limit(5)
                .map(b -> new AudienceRow(
                        b.getAirDate(),
                        b.getProgram() != null ? b.getProgram().getTitle() : "Без передачи",
                        b.getChannel() != null ? b.getChannel().getName() : "Без канала",
                        b.getViewers()
                ))
                .toList();

        return new ReportSnapshot(
                programs.size(),
                broadcasts.size(),
                ads.size(),
                revenue,
                broadcastsByCategory,
                programsByPresenter,
                totalViewers,
                avgViewers,
                topBroadcasts
        );
    }

    public record AudienceRow(LocalDate airDate, String programTitle, String channelName, Long viewers) {
    }

    public record ReportSnapshot(
            long totalPrograms,
            long totalBroadcasts,
            long totalAdBlocks,
            BigDecimal revenue,
            Map<String, Long> broadcastsByCategory,
            Map<String, Long> programsByPresenter,
            long totalViewers,
            long avgViewers,
            List<AudienceRow> topBroadcasts
    ) {
    }
}
