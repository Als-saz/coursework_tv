package ru.coursework.tvchanel.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.coursework.tvchanel.dto.ProgramForm;
import ru.coursework.tvchanel.model.Program;
import ru.coursework.tvchanel.service.CategoryService;
import ru.coursework.tvchanel.service.ChannelService;
import ru.coursework.tvchanel.service.PresenterService;
import ru.coursework.tvchanel.service.ProgramService;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/programs")
public class ProgramController {

    private final ProgramService programService;
    private final CategoryService categoryService;
    private final PresenterService presenterService;
    private final ChannelService channelService;
    private final List<String> ratings = List.of("0+", "6+", "12+", "16+", "18+");

    public ProgramController(ProgramService programService,
                             CategoryService categoryService,
                             PresenterService presenterService,
                             ChannelService channelService) {
        this.programService = programService;
        this.categoryService = categoryService;
        this.presenterService = presenterService;
        this.channelService = channelService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) Long presenterId,
                       @RequestParam(required = false) String rating,
                       Model model) {
        model.addAttribute("programs", programService.filter(categoryId, presenterId, rating));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("presenters", presenterService.findAll());
        model.addAttribute("ratingsOptions", ratings);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedPresenterId", presenterId);
        model.addAttribute("rating", rating);
        return "programs/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        Optional<Program> program = programService.findById(id);
        if (program.isEmpty()) {
            return "redirect:/programs";
        }
        model.addAttribute("program", program.get());
        model.addAttribute("broadcasts", program.get().getBroadcasts());
        return "programs/details";
    }

    @GetMapping("/new")
    public String newProgram(Model model) {
        model.addAttribute("form", new ProgramForm());
        addLookups(model);
        model.addAttribute("ratingsOptions", ratings);
        return "programs/form";
    }

    @GetMapping("/{id}/edit")
    public String editProgram(@PathVariable Long id, Model model) {
        Optional<Program> program = programService.findById(id);
        if (program.isEmpty()) {
            return "redirect:/programs";
        }
        model.addAttribute("form", toForm(program.get()));
        addLookups(model);
        model.addAttribute("ratingsOptions", ratings);
        return "programs/form";
    }

    @PostMapping
    public String saveProgram(@ModelAttribute("form") ProgramForm form) {
        Program program = form.getId() != null
                ? programService.findById(form.getId()).orElse(new Program())
                : new Program();
        program.setTitle(form.getTitle());
        program.setDescription(form.getDescription());
        program.setDurationMinutes(form.getDurationMinutes());
        program.setRating(form.getRating());
        program.setLive(form.isLive());
        program.setPremiereDate(form.getPremiereDate());
        program.setBudgetPerEpisode(form.getBudgetPerEpisode());
        program.setCategory(form.getCategoryId() != null ? categoryService.findById(form.getCategoryId()).orElse(null) : null);
        program.setPresenter(form.getPresenterId() != null ? presenterService.findById(form.getPresenterId()).orElse(null) : null);
        program.setChannel(form.getChannelId() != null ? channelService.findById(form.getChannelId()).orElse(null) : null);
        programService.save(program);
        return "redirect:/programs";
    }

    @PostMapping("/{id}/delete")
    public String deleteProgram(@PathVariable Long id) {
        programService.delete(id);
        return "redirect:/programs";
    }

    private void addLookups(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("presenters", presenterService.findAll());
        model.addAttribute("channels", channelService.findAll());
    }

    private ProgramForm toForm(Program program) {
        ProgramForm form = new ProgramForm();
        form.setId(program.getId());
        form.setTitle(program.getTitle());
        form.setDescription(program.getDescription());
        form.setDurationMinutes(program.getDurationMinutes());
        form.setRating(program.getRating());
        form.setLive(program.isLive());
        form.setPremiereDate(program.getPremiereDate());
        form.setBudgetPerEpisode(program.getBudgetPerEpisode());
        form.setCategoryId(program.getCategory() != null ? program.getCategory().getId() : null);
        form.setPresenterId(program.getPresenter() != null ? program.getPresenter().getId() : null);
        form.setChannelId(program.getChannel() != null ? program.getChannel().getId() : null);
        return form;
    }
}
