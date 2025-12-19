package ru.coursework.tvchanel.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.coursework.tvchanel.dto.AdBlockForm;
import ru.coursework.tvchanel.model.AdBlock;
import ru.coursework.tvchanel.service.AdBlockService;
import ru.coursework.tvchanel.service.BroadcastService;
import ru.coursework.tvchanel.model.Broadcast;

import java.time.LocalTime;
import java.util.Collections;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/adblocks")
public class AdBlockController {

    private final AdBlockService adBlockService;
    private final BroadcastService broadcastService;

    public AdBlockController(AdBlockService adBlockService, BroadcastService broadcastService) {
        this.adBlockService = adBlockService;
        this.broadcastService = broadcastService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("ads", adBlockService.findAll());
        model.addAttribute("broadcasts", broadcastService.findAll());
        return "ads/list";
    }

    @GetMapping("/new")
    public String newAd(@RequestParam(value = "broadcastId", required = false) Long broadcastId, Model model) {
        AdBlockForm form = new AdBlockForm();
        if (broadcastId == null) {
            broadcastId = broadcastService.findAll().stream().findFirst().map(Broadcast::getId).orElse(null);
        }
        form.setBroadcastId(broadcastId);
        form.setDurationSeconds(30);
        model.addAttribute("form", form);
        model.addAttribute("broadcasts", broadcastService.findAll());
        model.addAttribute("slots", computeSlots(broadcastId, null, form.getDurationSeconds()));
        return "ads/form";
    }

    @GetMapping("/{id}/edit")
    public String editAd(@PathVariable Long id, Model model) {
        return adBlockService.findById(id)
                .map(ad -> {
                    model.addAttribute("form", toForm(ad));
                    model.addAttribute("broadcasts", broadcastService.findAll());
                    model.addAttribute("slots", computeSlots(ad.getBroadcast() != null ? ad.getBroadcast().getId() : null, ad.getId(), ad.getDurationSeconds()));
                    return "ads/form";
                })
                .orElse("redirect:/adblocks");
    }

    @PostMapping
    public String save(@ModelAttribute("form") AdBlockForm form, Model model) {
        if (form.getBroadcastId() == null) {
            model.addAttribute("error", "Выберите эфир для размещения рекламы.");
            model.addAttribute("broadcasts", broadcastService.findAll());
            model.addAttribute("slots", computeSlots(null, form.getId(), form.getDurationSeconds()));
            return "ads/form";
        }
        List<LocalTime> selectedSlots = form.getSlotTimes() != null ? form.getSlotTimes() : Collections.emptyList();
        if (selectedSlots.isEmpty() && form.getSlotTime() != null) {
            selectedSlots = List.of(form.getSlotTime());
        }
        if (selectedSlots.isEmpty()) {
            model.addAttribute("error", "Выберите хотя бы один слот.");
            model.addAttribute("broadcasts", broadcastService.findAll());
            model.addAttribute("slots", computeSlots(form.getBroadcastId(), form.getId(), form.getDurationSeconds()));
            return "ads/form";
        }

        // Редактирование одного блока
        if (form.getId() != null) {
            LocalTime slot = selectedSlots.get(0);
            AdBlock ad = adBlockService.findById(form.getId()).orElse(new AdBlock());
            ad.setPartner(form.getPartner());
            ad.setDurationSeconds(form.getDurationSeconds() != null ? form.getDurationSeconds() : 30);
            ad.setRevenue(form.getRevenue());
            ad.setSlotTime(slot);
            broadcastService.findById(form.getBroadcastId()).ifPresent(ad::setBroadcast);

            if (hasOverlap(ad)) {
                model.addAttribute("error", "Слот уже занят: реклама не может пересекаться.");
                model.addAttribute("form", form);
                model.addAttribute("broadcasts", broadcastService.findAll());
                model.addAttribute("slots", computeSlots(form.getBroadcastId(), form.getId(), form.getDurationSeconds()));
                return "ads/form";
            }
            adBlockService.save(ad);
        } else {
            // Создание нескольких одинаковых блоков
            Set<LocalTime> uniqueSlots = new HashSet<>(selectedSlots);
            List<AdBlock> batch = new ArrayList<>();
            for (LocalTime slot : uniqueSlots) {
                AdBlock ad = new AdBlock();
                ad.setPartner(form.getPartner());
                ad.setDurationSeconds(form.getDurationSeconds() != null ? form.getDurationSeconds() : 30);
                ad.setRevenue(form.getRevenue());
                ad.setSlotTime(slot);
                broadcastService.findById(form.getBroadcastId()).ifPresent(ad::setBroadcast);
                if (hasOverlap(ad)) {
                    model.addAttribute("error", "Слот " + slot + " уже занят: выберите свободные слоты.");
                    model.addAttribute("form", form);
                    model.addAttribute("broadcasts", broadcastService.findAll());
                    model.addAttribute("slots", computeSlots(form.getBroadcastId(), form.getId(), form.getDurationSeconds()));
                    return "ads/form";
                }
                batch.add(ad);
            }
            adBlockService.saveAll(batch);
        }
        return "redirect:/adblocks";
    }

    @GetMapping("/bulk/new")
    public String bulkForm(Model model) {
        BulkAdForm form = new BulkAdForm();
        form.setFrom(java.time.LocalDate.now());
        form.setTo(java.time.LocalDate.now().plusDays(6));
        form.setDurationSeconds(30);
        form.setCount(10);
        model.addAttribute("form", form);
        model.addAttribute("channels", broadcastService.findAll().stream()
                .map(Broadcast::getChannel)
                .filter(c -> c != null)
                .distinct()
                .collect(Collectors.toList()));
        return "ads/bulk";
    }

    @PostMapping("/bulk")
    public String bulkCreate(@ModelAttribute("form") BulkAdForm form, Model model) {
        if (form.getFrom() == null || form.getTo() == null || form.getTo().isBefore(form.getFrom())) {
            model.addAttribute("error", "Укажите корректный диапазон дат.");
            model.addAttribute("channels", broadcastService.findAll().stream().map(Broadcast::getChannel).filter(c -> c != null).distinct().collect(Collectors.toList()));
            return "ads/bulk";
        }
        if (form.getCount() == null || form.getCount() <= 0) {
            model.addAttribute("error", "Количество должно быть больше 0.");
            model.addAttribute("channels", broadcastService.findAll().stream().map(Broadcast::getChannel).filter(c -> c != null).distinct().collect(Collectors.toList()));
            return "ads/bulk";
        }
        int duration = form.getDurationSeconds() != null ? form.getDurationSeconds() : 30;

        List<Broadcast> candidates = broadcastService.findAll().stream()
                .filter(b -> b.getAirDate() != null
                        && !b.getAirDate().isBefore(form.getFrom())
                        && !b.getAirDate().isAfter(form.getTo()))
                .filter(b -> form.getChannelId() == null || (b.getChannel() != null && form.getChannelId().equals(b.getChannel().getId())))
                .sorted(java.util.Comparator.comparing(Broadcast::getAirDate))
                .toList();

        if (candidates.isEmpty()) {
            model.addAttribute("error", "Нет эфиров в выбранном диапазоне.");
            model.addAttribute("channels", broadcastService.findAll().stream().map(Broadcast::getChannel).filter(c -> c != null).distinct().collect(Collectors.toList()));
            return "ads/bulk";
        }

        // Подготовка свободных слотов по каждому эфиру
        List<SlotPack> pools = new ArrayList<>();
        for (Broadcast b : candidates) {
            List<LocalTime> free = computeSlots(b.getId(), null, duration);
            if (!free.isEmpty()) {
                pools.add(new SlotPack(b, new ArrayList<>(free)));
            }
        }
        if (pools.isEmpty()) {
            model.addAttribute("error", "Нет свободных слотов для размещения рекламы.");
            model.addAttribute("channels", broadcastService.findAll().stream().map(Broadcast::getChannel).filter(c -> c != null).distinct().collect(Collectors.toList()));
            return "ads/bulk";
        }

        List<AdBlock> batch = new ArrayList<>();
        int remaining = form.getCount();
        int index = 0;
        while (remaining > 0 && !pools.isEmpty()) {
            SlotPack pack = pools.get(index % pools.size());
            if (pack.slots.isEmpty()) {
                pools.remove(index % pools.size());
                continue;
            }
            LocalTime slot = pack.slots.remove(0);
            AdBlock ad = new AdBlock();
            ad.setPartner(form.getPartner());
            ad.setDurationSeconds(duration);
            ad.setRevenue(form.getRevenue());
            ad.setSlotTime(slot);
            ad.setBroadcast(pack.broadcast);
            batch.add(ad);
            remaining--;
            index++;
        }

        if (remaining > 0) {
            model.addAttribute("error", "Свободных слотов недостаточно для равномерного размещения (" + form.getCount() + " шт).");
            model.addAttribute("channels", broadcastService.findAll().stream().map(Broadcast::getChannel).filter(c -> c != null).distinct().collect(Collectors.toList()));
            return "ads/bulk";
        }

        adBlockService.saveAll(batch);
        return "redirect:/adblocks";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        adBlockService.delete(id);
        return "redirect:/adblocks";
    }

    private AdBlockForm toForm(AdBlock ad) {
        AdBlockForm form = new AdBlockForm();
        form.setId(ad.getId());
        form.setPartner(ad.getPartner());
        form.setDurationSeconds(ad.getDurationSeconds());
        form.setRevenue(ad.getRevenue());
        form.setBroadcastId(ad.getBroadcast() != null ? ad.getBroadcast().getId() : null);
        form.setSlotTime(ad.getSlotTime());
        form.setSlotTimes(ad.getSlotTime() != null ? List.of(ad.getSlotTime()) : null);
        return form;
    }

    private List<LocalTime> computeSlots(Long broadcastId, Long currentAdId, Integer durationSeconds) {
        if (broadcastId == null) {
            return List.of();
        }
        int candidateDuration = durationSeconds != null ? durationSeconds : 30;
        return broadcastService.findById(broadcastId)
                .map(b -> {
                    List<LocalTime> slots = new ArrayList<>();
                    if (b.getStartTime() == null) {
                        return slots;
                    }
                    int durationMinutes = b.getProgram() != null && b.getProgram().getDurationMinutes() != null
                            ? b.getProgram().getDurationMinutes()
                            : 60;
                    List<AdBlock> existing = adBlockService.findByBroadcast(broadcastId);
                    LocalTime end = b.getStartTime().plusMinutes(durationMinutes);
                    LocalTime slot = b.getStartTime();
                    while (!slot.isAfter(end.minusSeconds(candidateDuration))) {
                        boolean occupied = false;
                        for (AdBlock ad : existing) {
                            if (currentAdId != null && currentAdId.equals(ad.getId())) {
                                continue;
                            }
                            LocalTime adStart = ad.getSlotTime();
                            if (adStart == null) {
                                continue;
                            }
                            int adDuration = ad.getDurationSeconds() != null ? ad.getDurationSeconds() : 30;
                            LocalTime adEnd = adStart.plusSeconds(adDuration);
                            LocalTime candidateEnd = slot.plusSeconds(candidateDuration);
                            if (slot.isBefore(adEnd) && adStart.isBefore(candidateEnd)) {
                                occupied = true;
                                break;
                            }
                        }
                        if (!occupied) {
                            slots.add(slot);
                        }
                        slot = slot.plusMinutes(15);
                    }
                    return slots;
                })
                .orElse(List.of());
    }

    private boolean hasOverlap(AdBlock ad) {
        if (ad.getBroadcast() == null || ad.getSlotTime() == null) {
            return false;
        }
        List<AdBlock> existing = adBlockService.findByBroadcast(ad.getBroadcast().getId());
        int duration = ad.getDurationSeconds() != null ? ad.getDurationSeconds() : 30;
        LocalTime newStart = ad.getSlotTime();
        LocalTime newEnd = newStart.plusSeconds(duration);
        for (AdBlock other : existing) {
            if (ad.getId() != null && ad.getId().equals(other.getId())) {
                continue;
            }
            LocalTime otherStart = other.getSlotTime();
            if (otherStart == null) {
                continue;
            }
            int otherDuration = other.getDurationSeconds() != null ? other.getDurationSeconds() : 30;
            LocalTime otherEnd = otherStart.plusSeconds(otherDuration);
            if (newStart.isBefore(otherEnd) && otherStart.isBefore(newEnd)) {
                return true;
            }
        }
        return false;
    }

    public static class BulkAdForm {
        private java.time.LocalDate from;
        private java.time.LocalDate to;
        private Long channelId;
        private String partner;
        private Integer durationSeconds;
        private Integer count;
        private java.math.BigDecimal revenue;

        public java.time.LocalDate getFrom() {
            return from;
        }

        public void setFrom(java.time.LocalDate from) {
            this.from = from;
        }

        public java.time.LocalDate getTo() {
            return to;
        }

        public void setTo(java.time.LocalDate to) {
            this.to = to;
        }

        public Long getChannelId() {
            return channelId;
        }

        public void setChannelId(Long channelId) {
            this.channelId = channelId;
        }

        public String getPartner() {
            return partner;
        }

        public void setPartner(String partner) {
            this.partner = partner;
        }

        public Integer getDurationSeconds() {
            return durationSeconds;
        }

        public void setDurationSeconds(Integer durationSeconds) {
            this.durationSeconds = durationSeconds;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }

        public java.math.BigDecimal getRevenue() {
            return revenue;
        }

        public void setRevenue(java.math.BigDecimal revenue) {
            this.revenue = revenue;
        }
    }

    private record SlotPack(Broadcast broadcast, List<LocalTime> slots) {
    }
}
