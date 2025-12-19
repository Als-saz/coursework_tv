package ru.coursework.tvchanel.web;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.coursework.tvchanel.model.Broadcast;
import ru.coursework.tvchanel.service.BroadcastService;
import ru.coursework.tvchanel.service.ChannelService;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/audience")
public class AudienceController {

    private final BroadcastService broadcastService;
    private final ChannelService channelService;

    public AudienceController(BroadcastService broadcastService, ChannelService channelService) {
        this.broadcastService = broadcastService;
        this.channelService = channelService;
    }

    @GetMapping
    public String list(@RequestParam(value = "from", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate from,
                       @RequestParam(value = "to", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate to,
                       @RequestParam(value = "channelId", required = false) Long channelId,
                       Model model) {
        LocalDate today = LocalDate.now();
        LocalDate fromDate = from != null ? from : today.minusDays(30);
        LocalDate toDate = to != null ? to : today;
        if (toDate.isAfter(today)) {
            toDate = today;
        }
        if (fromDate.isAfter(toDate)) {
            LocalDate tmp = fromDate;
            fromDate = toDate;
            toDate = tmp;
        }

        List<Broadcast> broadcasts = broadcastService.getScheduleRange(fromDate, toDate, channelId).stream()
                .filter(b -> b.getAirDate() != null && !b.getAirDate().isAfter(today))
                .toList();

        model.addAttribute("broadcasts", broadcasts);
        model.addAttribute("dateFrom", fromDate);
        model.addAttribute("dateTo", toDate);
        model.addAttribute("channels", channelService.findAll());
        model.addAttribute("selectedChannelId", channelId);
        return "audience/index";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam(value = "viewers", required = false) Long viewers,
                         @RequestParam(value = "from", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate from,
                         @RequestParam(value = "to", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate to,
                         @RequestParam(value = "channelId", required = false) Long channelId,
                         RedirectAttributes redirectAttributes) {
        if (viewers != null && viewers < 0) {
            redirectAttributes.addFlashAttribute("error", "Просмотры не могут быть меньше 0.");
            return "redirect:" + buildRedirect(from, to, channelId);
        }
        broadcastService.findById(id).ifPresent(broadcast -> {
            broadcast.setViewers(viewers);
            broadcastService.save(broadcast);
        });
        return "redirect:" + buildRedirect(from, to, channelId);
    }

    private String buildRedirect(LocalDate from, LocalDate to, Long channelId) {
        StringBuilder url = new StringBuilder("/audience");
        if (from != null || to != null || channelId != null) {
            url.append("?");
            if (from != null) {
                url.append("from=").append(from);
            }
            if (to != null) {
                if (url.charAt(url.length() - 1) != '?') {
                    url.append("&");
                }
                url.append("to=").append(to);
            }
            if (channelId != null) {
                if (url.charAt(url.length() - 1) != '?') {
                    url.append("&");
                }
                url.append("channelId=").append(channelId);
            }
        }
        return url.toString();
    }
}
