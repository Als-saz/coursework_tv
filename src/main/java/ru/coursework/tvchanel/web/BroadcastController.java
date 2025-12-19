package ru.coursework.tvchanel.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.coursework.tvchanel.dto.BroadcastForm;
import ru.coursework.tvchanel.model.Broadcast;
import ru.coursework.tvchanel.model.Program;
import ru.coursework.tvchanel.service.BroadcastService;
import ru.coursework.tvchanel.service.CategoryService;
import ru.coursework.tvchanel.service.ChannelService;
import ru.coursework.tvchanel.service.ProgramService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/broadcasts")
public class BroadcastController {

    private final BroadcastService broadcastService;
    private final ProgramService programService;
    private final ChannelService channelService;
    private final CategoryService categoryService;

    public BroadcastController(BroadcastService broadcastService,
                               ProgramService programService,
                               ChannelService channelService,
                               CategoryService categoryService) {
        this.broadcastService = broadcastService;
        this.programService = programService;
        this.channelService = channelService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@RequestParam(value = "date", required = false) String date,
                       @RequestParam(value = "from", required = false) String from,
                       @RequestParam(value = "to", required = false) String to,
                       @RequestParam(value = "channelId", required = false) Long channelId,
                       Model model) {
        // backward compatibility: if "date" provided, treat as both from/to
        LocalDate fromDate = from != null ? LocalDate.parse(from) : (date != null ? LocalDate.parse(date) : LocalDate.now());
        LocalDate toDate = to != null ? LocalDate.parse(to) : fromDate;
        if (toDate.isBefore(fromDate)) {
            LocalDate tmp = fromDate;
            fromDate = toDate;
            toDate = tmp;
        }

        List<Broadcast> broadcasts = broadcastService.getScheduleRange(fromDate, toDate, channelId);
        Map<LocalDate, List<Broadcast>> grouped = new LinkedHashMap<>();
        for (Broadcast b : broadcasts) {
            grouped.computeIfAbsent(b.getAirDate(), k -> new java.util.ArrayList<>()).add(b);
        }
        List<LocalDate> days = new java.util.ArrayList<>(grouped.keySet());

        model.addAttribute("broadcasts", broadcasts);
        model.addAttribute("groupedBroadcasts", grouped);
        model.addAttribute("dates", days);
        model.addAttribute("dateFrom", fromDate);
        model.addAttribute("dateTo", toDate);
        model.addAttribute("channels", channelService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("selectedChannelId", channelId);
        model.addAttribute("programs", programService.findAll());
        if (!model.containsAttribute("form")) {
            BroadcastForm form = new BroadcastForm();
            form.setAirDate(fromDate);
            form.setEndDate(toDate);
            form.setRecurrenceMode("DAILY");
            model.addAttribute("form", form);
        }
        return "broadcasts/list";
    }

    @GetMapping("/new")
    public String newBroadcast(@RequestParam(value = "programId", required = false) Long programId, Model model) {
        BroadcastForm form = new BroadcastForm();
        form.setProgramId(programId);
        form.setAirDate(java.time.LocalDate.now());
        model.addAttribute("form", form);
        addLookups(model);
        return "broadcasts/form";
    }

    @GetMapping("/{id}/edit")
    public String editBroadcast(@PathVariable Long id, Model model) {
        return broadcastService.findById(id)
                .map(broadcast -> {
                    model.addAttribute("form", toForm(broadcast));
                    addLookups(model);
                    return "broadcasts/form";
                })
                .orElse("redirect:/broadcasts");
    }

    @PostMapping
    public String saveBroadcast(@ModelAttribute("form") BroadcastForm form, Model model) {
        Broadcast broadcast = form.getId() != null
                ? broadcastService.findById(form.getId()).orElse(new Broadcast())
                : new Broadcast();
        broadcast.setAirDate(form.getAirDate());
        broadcast.setStartTime(form.getStartTime());
        broadcast.setLive(form.isLive());
        broadcast.setProgram(form.getProgramId() != null ? programService.findById(form.getProgramId()).orElse(null) : null);
        broadcast.setChannel(form.getChannelId() != null ? channelService.findById(form.getChannelId()).orElse(null) : null);
        if (broadcast.getAirDate() == null) {
            broadcast.setAirDate(java.time.LocalDate.now());
        }

        Program program = broadcast.getProgram();
        if (program == null || program.getDurationMinutes() == null) {
            model.addAttribute("error", "У передачи должна быть указана длительность.");
            model.addAttribute("form", form);
            addLookups(model);
            return "broadcasts/form";
        }
        int duration = program.getDurationMinutes();
        boolean conflict = broadcastService.hasOverlap(
                broadcast.getAirDate(),
                broadcast.getChannel() != null ? broadcast.getChannel().getId() : null,
                broadcast.getStartTime(),
                duration,
                broadcast.getId()
        );
        if (conflict) {
            model.addAttribute("error", "На выбранном канале в это время уже стоит другая передача.");
            model.addAttribute("form", form);
            addLookups(model);
            return "broadcasts/form";
        }

        broadcastService.save(broadcast);
        String redirect = "/broadcasts?from=" + broadcast.getAirDate() + "&to=" + broadcast.getAirDate();
        if (broadcast.getChannel() != null && broadcast.getChannel().getId() != null) {
            redirect += "&channelId=" + broadcast.getChannel().getId();
        }
        return "redirect:" + redirect;
    }

    @PostMapping("/{id}/delete")
    public String deleteBroadcast(@PathVariable Long id) {
        broadcastService.delete(id);
        return "redirect:/broadcasts";
    }

    @GetMapping("/recurring/new")
    public String newRecurring(Model model) {
        BroadcastForm form = new BroadcastForm();
        form.setAirDate(LocalDate.now());
        form.setEndDate(LocalDate.now().plusDays(7));
        form.setRecurrenceMode("DAILY");
        model.addAttribute("form", form);
        addRecurringLookups(model);
        return "broadcasts/recurring";
    }

    @PostMapping("/recurring")
    public String createRecurring(@ModelAttribute("form") BroadcastForm form,
                                  Model model) {
        LocalDate from = form.getAirDate() != null ? form.getAirDate() : LocalDate.now();
        LocalDate to = form.getEndDate() != null ? form.getEndDate() : from;
        Set<java.time.DayOfWeek> days = form.getDays();
        Long programId = form.getProgramId();
        Long channelId = form.getChannelId();
        LocalTime start = form.getStartTime();

        if (start == null || to.isBefore(from)) {
            model.addAttribute("errorRecurring", "Укажите время эфира и корректный диапазон дат.");
            addRecurringLookups(model);
            return "broadcasts/recurring";
        }

        Program program = programId != null ? programService.findById(programId).orElse(null) : null;
        var channel = channelId != null ? channelService.findById(channelId).orElse(null) : null;
        if (program == null || program.getDurationMinutes() == null || channel == null) {
            model.addAttribute("errorRecurring", "Выберите передачу с длительностью и канал.");
            addRecurringLookups(model);
            return "broadcasts/recurring";
        }
        if ("DAILY".equalsIgnoreCase(form.getRecurrenceMode())) {
            days = Set.of(java.time.DayOfWeek.MONDAY, java.time.DayOfWeek.TUESDAY, java.time.DayOfWeek.WEDNESDAY,
                    java.time.DayOfWeek.THURSDAY, java.time.DayOfWeek.FRIDAY, java.time.DayOfWeek.SATURDAY, java.time.DayOfWeek.SUNDAY);
        }
        int duration = program.getDurationMinutes();
        broadcastService.createRecurring(
                from, to, days, program, channel, start, form.isLive(), duration
        );
        return "redirect:/broadcasts?from=" + from + "&to=" + to + (channelId != null ? "&channelId=" + channelId : "");
    }

    private void addLookups(Model model) {
        model.addAttribute("programs", programService.findAll());
        model.addAttribute("channels", channelService.findAll());
    }

    private void addRecurringLookups(Model model) {
        model.addAttribute("programs", programService.findAll());
        model.addAttribute("channels", channelService.findAll());
        model.addAttribute("daysList", Arrays.asList(java.time.DayOfWeek.values()));
        model.addAttribute("dayNames", List.of("Пн","Вт","Ср","Чт","Пт","Сб","Вс"));
    }

    private BroadcastForm toForm(Broadcast broadcast) {
        BroadcastForm form = new BroadcastForm();
        form.setId(broadcast.getId());
        form.setAirDate(broadcast.getAirDate());
        form.setStartTime(broadcast.getStartTime());
        form.setLive(broadcast.isLive());
        form.setProgramId(broadcast.getProgram() != null ? broadcast.getProgram().getId() : null);
        form.setChannelId(broadcast.getChannel() != null ? broadcast.getChannel().getId() : null);
        return form;
    }
}
