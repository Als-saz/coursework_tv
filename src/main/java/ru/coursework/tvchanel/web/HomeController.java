package ru.coursework.tvchanel.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.coursework.tvchanel.model.Broadcast;
import ru.coursework.tvchanel.service.BroadcastService;
import ru.coursework.tvchanel.service.CategoryService;
import ru.coursework.tvchanel.service.ChannelService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    private final BroadcastService broadcastService;
    private final ChannelService channelService;
    private final CategoryService categoryService;

    public HomeController(BroadcastService broadcastService, ChannelService channelService, CategoryService categoryService) {
        this.broadcastService = broadcastService;
        this.channelService = channelService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String index(@RequestParam(value = "date", required = false) String date,
                        @RequestParam(value = "channelId", required = false) Long channelId,
                        @RequestParam(value = "categoryId", required = false) Long categoryId,
                        Model model) {
        LocalDate targetDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        List<Broadcast> schedule = broadcastService.getSchedule(targetDate, channelId);

        if (categoryId != null) {
            schedule = schedule.stream()
                    .filter(b -> b.getProgram() != null && b.getProgram().getCategory() != null && categoryId.equals(b.getProgram().getCategory().getId()))
                    .collect(Collectors.toList());
        }

        model.addAttribute("date", targetDate);
        model.addAttribute("schedule", schedule);
        model.addAttribute("channels", channelService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("selectedChannelId", channelId);
        model.addAttribute("selectedCategoryId", categoryId);
        return "index";
    }
}
