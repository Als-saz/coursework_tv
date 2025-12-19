package ru.coursework.tvchanel.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.coursework.tvchanel.dto.UserForm;
import ru.coursework.tvchanel.model.Category;
import ru.coursework.tvchanel.model.Channel;
import ru.coursework.tvchanel.model.Presenter;
import ru.coursework.tvchanel.model.Role;
import ru.coursework.tvchanel.service.CategoryService;
import ru.coursework.tvchanel.service.ChannelService;
import ru.coursework.tvchanel.service.PresenterService;
import ru.coursework.tvchanel.service.UserService;

import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final CategoryService categoryService;
    private final PresenterService presenterService;
    private final ChannelService channelService;
    private final List<String> rolesOptions = List.of("ROLE_VIEWER", "ROLE_EDITOR", "ROLE_ADMIN");

    public AdminController(UserService userService,
                           CategoryService categoryService,
                           PresenterService presenterService,
                           ChannelService channelService) {
        this.userService = userService;
        this.categoryService = categoryService;
        this.presenterService = presenterService;
        this.channelService = channelService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("usersCount", userService.findAll().size());
        model.addAttribute("categoriesCount", categoryService.findAll().size());
        model.addAttribute("presentersCount", presenterService.findAll().size());
        model.addAttribute("channelsCount", channelService.findAll().size());
        return "admin/index";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("rolesOptions", rolesOptions);
        return "admin/users";
    }

    @PostMapping("/users")
    public String createUser(@ModelAttribute("form") UserForm form, @RequestParam(value = "roles", required = false) List<String> roles) {
        Set<Role> toAssign = new java.util.HashSet<>();
        List<String> requested = roles != null ? roles : (form.getRole() != null ? List.of(form.getRole()) : List.of("ROLE_VIEWER"));
        for (String r : requested) {
            toAssign.add(userService.getOrCreateRole(r));
        }
        userService.createUser(form.getUsername(), form.getPassword(), form.getFullName(), toAssign);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String updateRole(@PathVariable Long id, @RequestParam(value = "roles", required = false) List<String> roles) {
        return userService.findById(id)
                .map(user -> {
                    Set<Role> toAssign = new java.util.HashSet<>();
                    List<String> requested = roles != null ? roles : List.of();
                    for (String r : requested) {
                        toAssign.add(userService.getOrCreateRole(r));
                    }
                    user.setRoles(toAssign);
                    userService.save(user);
                    return "redirect:/admin/users";
                })
                .orElse("redirect:/admin/users");
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/catalogs")
    public String catalogs(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("presenters", presenterService.findAll());
        model.addAttribute("channels", channelService.findAll());
        model.addAttribute("newCategory", new Category());
        model.addAttribute("newPresenter", new Presenter());
        model.addAttribute("newChannel", new Channel());
        return "admin/catalogs";
    }

    @PostMapping("/categories")
    public String saveCategory(@ModelAttribute("newCategory") Category category) {
        categoryService.save(category);
        return "redirect:/admin/catalogs";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return "redirect:/admin/catalogs";
    }

    @PostMapping("/presenters")
    public String savePresenter(@ModelAttribute("newPresenter") Presenter presenter) {
        presenterService.save(presenter);
        return "redirect:/admin/catalogs";
    }

    @PostMapping("/presenters/{id}/delete")
    public String deletePresenter(@PathVariable Long id) {
        presenterService.delete(id);
        return "redirect:/admin/catalogs";
    }

    @PostMapping("/channels")
    public String saveChannel(@ModelAttribute("newChannel") Channel channel) {
        channelService.save(channel);
        return "redirect:/admin/catalogs";
    }

    @PostMapping("/channels/{id}/delete")
    public String deleteChannel(@PathVariable Long id) {
        channelService.delete(id);
        return "redirect:/admin/catalogs";
    }
}
