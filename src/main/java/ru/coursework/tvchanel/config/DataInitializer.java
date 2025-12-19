package ru.coursework.tvchanel.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.coursework.tvchanel.model.AdBlock;
import ru.coursework.tvchanel.model.Broadcast;
import ru.coursework.tvchanel.model.Category;
import ru.coursework.tvchanel.model.Channel;
import ru.coursework.tvchanel.model.Presenter;
import ru.coursework.tvchanel.model.Program;
import ru.coursework.tvchanel.model.Role;
import ru.coursework.tvchanel.model.Expense;
import ru.coursework.tvchanel.repository.UserRepository;
import ru.coursework.tvchanel.service.AdBlockService;
import ru.coursework.tvchanel.service.BroadcastService;
import ru.coursework.tvchanel.service.CategoryService;
import ru.coursework.tvchanel.service.ChannelService;
import ru.coursework.tvchanel.service.ExpenseService;
import ru.coursework.tvchanel.service.PresenterService;
import ru.coursework.tvchanel.service.ProgramService;
import ru.coursework.tvchanel.service.UserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryService categoryService;
    private final ChannelService channelService;
    private final PresenterService presenterService;
    private final ProgramService programService;
    private final BroadcastService broadcastService;
    private final AdBlockService adBlockService;
    private final ExpenseService expenseService;
    private final UserService userService;
    private final UserRepository userRepository;

    public DataInitializer(CategoryService categoryService,
                           ChannelService channelService,
                           PresenterService presenterService,
                           ProgramService programService,
                           BroadcastService broadcastService,
                           AdBlockService adBlockService,
                           ExpenseService expenseService,
                           UserService userService,
                           UserRepository userRepository) {
        this.categoryService = categoryService;
        this.channelService = channelService;
        this.presenterService = presenterService;
        this.programService = programService;
        this.broadcastService = broadcastService;
        this.adBlockService = adBlockService;
        this.expenseService = expenseService;
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        Role viewer = userService.getOrCreateRole("ROLE_VIEWER");
        Role editor = userService.getOrCreateRole("ROLE_EDITOR");
        Role admin = userService.getOrCreateRole("ROLE_ADMIN");

        userRepository.findByUsername("admin").orElseGet(() ->
                userService.createUser("admin", "admin", "Администратор", Set.of(admin, editor))
        );
        userRepository.findByUsername("editor").orElseGet(() ->
                userService.createUser("editor", "editor", "Редактор", Set.of(editor))
        );

        if (categoryService.findAll().isEmpty()) {
            List<Category> categories = List.of(
                    new Category(null, "Новости"),
                    new Category(null, "Шоу"),
                    new Category(null, "Спорт"),
                    new Category(null, "Фильмы"),
                    new Category(null, "Детям")
            );
            categories.forEach(categoryService::save);
        }

        if (channelService.findAll().isEmpty()) {
            Channel main = new Channel("ALEXEYSHOW", "Главный телеканал ALEXEYSHOW");
            main.setRentPerDay(BigDecimal.valueOf(70000));
            channelService.save(main);

            Channel sportSub = new Channel("ALEXEYSHOW+ Спорт", "Спортивный субканал");
            sportSub.setRentPerDay(BigDecimal.valueOf(45000));
            channelService.save(sportSub);
        }

        if (presenterService.findAll().isEmpty()) {
            Presenter alexey = new Presenter("Алексей Ведущий", "Лицо канала ALEXEYSHOW");
            alexey.setFeePerEpisode(BigDecimal.valueOf(60000));
            presenterService.save(alexey);

            Presenter maria = new Presenter("Мария Светлова", "Ведущая новостей");
            maria.setFeePerEpisode(BigDecimal.valueOf(40000));
            presenterService.save(maria);

            Presenter ivan = new Presenter("Иван Спортивный", "Обозреватель спорта");
            ivan.setFeePerEpisode(BigDecimal.valueOf(35000));
            presenterService.save(ivan);
        }

        if (programService.findAll().isEmpty()) {
            Category news = categoryService.findAll().stream().filter(c -> c.getName().equals("Новости")).findFirst().orElse(null);
            Category show = categoryService.findAll().stream().filter(c -> c.getName().equals("Шоу")).findFirst().orElse(null);
            Category sport = categoryService.findAll().stream().filter(c -> c.getName().equals("Спорт")).findFirst().orElse(null);
            Presenter alexey = presenterService.findAll().stream().filter(p -> p.getFullName().contains("Алексей")).findFirst().orElse(null);
            Presenter maria = presenterService.findAll().stream().filter(p -> p.getFullName().contains("Мария")).findFirst().orElse(null);
            Presenter ivan = presenterService.findAll().stream().filter(p -> p.getFullName().contains("Иван")).findFirst().orElse(null);
            Channel mainChannel = channelService.findAll().stream().filter(c -> c.getName().equals("ALEXEYSHOW")).findFirst().orElse(null);
            Channel sportChannel = channelService.findAll().stream().filter(c -> c.getName().contains("Спорт")).findFirst().orElse(null);

            Program morningShow = new Program();
            morningShow.setTitle("Утро с ALEXEYSHOW");
            morningShow.setDescription("Главное утреннее шоу канала с гостями и прямыми включениями.");
            morningShow.setDurationMinutes(90);
            morningShow.setRating("6+");
            morningShow.setLive(true);
            morningShow.setCategory(show);
            morningShow.setPresenter(alexey);
            morningShow.setChannel(mainChannel);
            morningShow.setBudgetPerEpisode(BigDecimal.valueOf(90000));
            morningShow.setPricePerMinuteForecast(BigDecimal.valueOf(5200));
            programService.save(morningShow);

            Program newsProgram = new Program();
            newsProgram.setTitle("Новости ALEXEYSHOW");
            newsProgram.setDescription("Ключевые новости дня с аналитикой.");
            newsProgram.setDurationMinutes(30);
            newsProgram.setRating("12+");
            newsProgram.setLive(true);
            newsProgram.setCategory(news);
            newsProgram.setPresenter(maria);
            newsProgram.setChannel(mainChannel);
            newsProgram.setBudgetPerEpisode(BigDecimal.valueOf(65000));
            newsProgram.setPricePerMinuteForecast(BigDecimal.valueOf(6000));
            programService.save(newsProgram);

            Program sportHour = new Program();
            sportHour.setTitle("Час спорта");
            sportHour.setDescription("Обзор спортивных событий и прямые включения.");
            sportHour.setDurationMinutes(60);
            sportHour.setRating("0+");
            sportHour.setLive(true);
            sportHour.setCategory(sport);
            sportHour.setPresenter(ivan);
            sportHour.setChannel(sportChannel);
            sportHour.setBudgetPerEpisode(BigDecimal.valueOf(50000));
            sportHour.setPricePerMinuteForecast(BigDecimal.valueOf(3500));
            programService.save(sportHour);
        }

        if (broadcastService.getSchedule(LocalDate.now(), null).isEmpty()) {
            Channel mainChannel = channelService.findAll().stream().filter(c -> c.getName().equals("ALEXEYSHOW")).findFirst().orElse(null);
            Channel sportChannel = channelService.findAll().stream().filter(c -> c.getName().contains("Спорт")).findFirst().orElse(null);
            Program morningShow = programService.findAll().stream().filter(p -> p.getTitle().contains("Утро")).findFirst().orElse(null);
            Program newsProgram = programService.findAll().stream().filter(p -> p.getTitle().contains("Новости")).findFirst().orElse(null);
            Program sportHour = programService.findAll().stream().filter(p -> p.getTitle().contains("спорт")).findFirst().orElse(null);

            Broadcast b1 = new Broadcast();
            b1.setAirDate(LocalDate.now());
            b1.setStartTime(LocalTime.of(7, 0));
            b1.setLive(true);
            b1.setProgram(morningShow);
            b1.setChannel(mainChannel);
            broadcastService.save(b1);

            Broadcast b2 = new Broadcast();
            b2.setAirDate(LocalDate.now());
            b2.setStartTime(LocalTime.of(12, 0));
            b2.setLive(true);
            b2.setProgram(newsProgram);
            b2.setChannel(mainChannel);
            broadcastService.save(b2);

            Broadcast b3 = new Broadcast();
            b3.setAirDate(LocalDate.now());
            b3.setStartTime(LocalTime.of(18, 0));
            b3.setLive(true);
            b3.setProgram(sportHour);
            b3.setChannel(sportChannel);
            broadcastService.save(b3);

            AdBlock ad1 = new AdBlock();
            ad1.setBroadcast(b2);
            ad1.setPartner("TechSoft");
            ad1.setDurationSeconds(30);
            ad1.setRevenue(BigDecimal.valueOf(5000));
            ad1.setSlotTime(LocalTime.of(12, 0));
            adBlockService.save(ad1);
        }

        if (expenseService.findBetween(LocalDate.now().minusDays(30), LocalDate.now().plusDays(1), null).isEmpty()) {
            Channel mainChannel = channelService.findAll().stream().filter(c -> c.getName().equals("ALEXEYSHOW")).findFirst().orElse(null);
            Expense studioRent = new Expense();
            studioRent.setDate(LocalDate.now().minusDays(1));
            studioRent.setTitle("Аренда студии");
            studioRent.setCategory("Аренда");
            studioRent.setAmount(BigDecimal.valueOf(120000));
            studioRent.setChannel(mainChannel);
            expenseService.save(studioRent);

            Expense marketing = new Expense();
            marketing.setDate(LocalDate.now().minusDays(2));
            marketing.setTitle("Маркетинг кампании ALEXEYSHOW");
            marketing.setCategory("Маркетинг");
            marketing.setAmount(BigDecimal.valueOf(80000));
            expenseService.save(marketing);
        }
    }
}
