package ru.coursework.tvchanel.service;

import org.springframework.stereotype.Service;
import ru.coursework.tvchanel.model.AdBlock;
import ru.coursework.tvchanel.model.Broadcast;
import ru.coursework.tvchanel.model.Expense;
import ru.coursework.tvchanel.model.Program;
import ru.coursework.tvchanel.repository.AdBlockRepository;
import ru.coursework.tvchanel.repository.BroadcastRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FinanceService {

    private final BroadcastRepository broadcastRepository;
    private final AdBlockRepository adBlockRepository;
    private final ExpenseService expenseService;

    public FinanceService(BroadcastRepository broadcastRepository, AdBlockRepository adBlockRepository, ExpenseService expenseService) {
        this.broadcastRepository = broadcastRepository;
        this.adBlockRepository = adBlockRepository;
        this.expenseService = expenseService;
    }

    public FinanceSnapshot calculate(LocalDate from, LocalDate to, Long channelId) {
        LocalDate start = from != null ? from : LocalDate.now().minusDays(7);
        LocalDate end = to != null ? to : LocalDate.now();

        List<Broadcast> broadcasts = broadcastRepository.findAll().stream()
                .filter(b -> b.getAirDate() != null && !b.getAirDate().isBefore(start) && !b.getAirDate().isAfter(end))
                .filter(b -> channelId == null || (b.getChannel() != null && channelId.equals(b.getChannel().getId())))
                .collect(Collectors.toList());

        List<AdBlock> ads = adBlockRepository.findAll().stream()
                .filter(ad -> ad.getBroadcast() != null && ad.getBroadcast().getAirDate() != null)
                .filter(ad -> {
                    LocalDate d = ad.getBroadcast().getAirDate();
                    return !d.isBefore(start) && !d.isAfter(end);
                })
                .filter(ad -> channelId == null || (ad.getBroadcast().getChannel() != null && channelId.equals(ad.getBroadcast().getChannel().getId())))
                .collect(Collectors.toList());

        List<Expense> manualExpenses = expenseService.findBetween(start, end, channelId);

        BigDecimal incomeFact = ads.stream()
                .map(a -> a.getRevenue() == null ? BigDecimal.ZERO : a.getRevenue())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal incomePlan = broadcasts.stream()
                .map(this::planIncomeForBroadcast)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<ExpenseRow> expenseRows = new ArrayList<>();
        for (Broadcast b : broadcasts) {
            BigDecimal budget = budgetForProgram(b.getProgram());
            BigDecimal total = budget;
            expenseRows.add(new ExpenseRow(
                    b.getAirDate(),
                    b.getProgram() != null ? b.getProgram().getTitle() : "Без передачи",
                    b.getChannel() != null ? b.getChannel().getName() : "-",
                    budget,
                    BigDecimal.ZERO,
                    total,
                    false,
                    null
            ));
        }

        for (Expense e : manualExpenses) {
            BigDecimal amount = getSafe(e.getAmount());
            expenseRows.add(new ExpenseRow(
                    e.getDate(),
                    e.getTitle(),
                    e.getChannel() != null ? e.getChannel().getName() : "-",
                    BigDecimal.ZERO,
                    amount,
                    amount,
                    true,
                    e.getId()
            ));
        }

        BigDecimal expensesTotal = expenseRows.stream()
                .map(ExpenseRow::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal profit = incomeFact.subtract(expensesTotal);

        expenseRows.sort(Comparator.comparing(ExpenseRow::date));

        Map<LocalDate, DayPoint> points = new HashMap<>();
        for (Broadcast b : broadcasts) {
            LocalDate d = b.getAirDate();
            points.putIfAbsent(d, new DayPoint(d, BigDecimal.ZERO, BigDecimal.ZERO));
            DayPoint p = points.get(d);
            p.planned(p.planned().add(planIncomeForBroadcast(b)));
            p.expenses(p.expenses().add(budgetForProgram(b.getProgram())));
        }
        for (Expense e : manualExpenses) {
            LocalDate d = e.getDate();
            if (d == null) continue;
            points.putIfAbsent(d, new DayPoint(d, BigDecimal.ZERO, BigDecimal.ZERO));
            DayPoint p = points.get(d);
            p.expenses(p.expenses().add(getSafe(e.getAmount())));
        }
        for (AdBlock ad : ads) {
            LocalDate d = ad.getBroadcast().getAirDate();
            points.putIfAbsent(d, new DayPoint(d, BigDecimal.ZERO, BigDecimal.ZERO));
            DayPoint p = points.get(d);
            p.income(p.income().add(getSafe(ad.getRevenue())));
        }
        List<DayPoint> trend = points.values().stream()
                .sorted(Comparator.comparing(DayPoint::date))
                .toList();

        return new FinanceSnapshot(
                start,
                end,
                incomeFact,
                expensesTotal,
                profit,
                incomePlan,
                ads.stream().map(this::toIncomeRow).toList(),
                expenseRows,
                trend
        );
    }

    private BigDecimal planIncomeForBroadcast(Broadcast b) {
        Program p = b.getProgram();
        if (p == null || p.getPricePerMinuteForecast() == null || p.getDurationMinutes() == null) {
            return BigDecimal.ZERO;
        }
        return p.getPricePerMinuteForecast()
                .multiply(BigDecimal.valueOf(p.getDurationMinutes()))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal budgetForProgram(Program program) {
        if (program == null) return BigDecimal.ZERO;
        return getSafe(program.getBudgetPerEpisode());
    }

    private BigDecimal getSafe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private IncomeRow toIncomeRow(AdBlock ad) {
        Broadcast b = ad.getBroadcast();
        return new IncomeRow(
                b != null ? b.getAirDate() : null,
                b != null && b.getProgram() != null ? b.getProgram().getTitle() : "-",
                ad.getPartner(),
                getSafe(ad.getRevenue())
        );
    }

    public record FinanceSnapshot(
            LocalDate from,
            LocalDate to,
            BigDecimal income,
            BigDecimal expenses,
            BigDecimal profit,
            BigDecimal planIncome,
            List<IncomeRow> incomeRows,
            List<ExpenseRow> expenseRows,
            List<DayPoint> trend
    ) {
    }

    public record IncomeRow(LocalDate date, String program, String partner, BigDecimal amount) {
    }

    public record ExpenseRow(LocalDate date,
                             String item,
                             String channel,
                             BigDecimal budget,
                             BigDecimal other,
                             BigDecimal total,
                             boolean manual,
                             Long expenseId) {
    }

    public static class DayPoint {
        private LocalDate date;
        private BigDecimal income;
        private BigDecimal expenses;
        private BigDecimal planned;

        public DayPoint(LocalDate date, BigDecimal income, BigDecimal expenses) {
            this.date = date;
            this.income = income;
            this.expenses = expenses;
            this.planned = BigDecimal.ZERO;
        }

        public LocalDate date() {
            return date;
        }

        public BigDecimal income() {
            return income;
        }

        public void income(BigDecimal income) {
            this.income = income;
        }

        public BigDecimal expenses() {
            return expenses;
        }

        public void expenses(BigDecimal expenses) {
            this.expenses = expenses;
        }

        public BigDecimal planned() {
            return planned;
        }

        public void planned(BigDecimal planned) {
            this.planned = planned;
        }
    }
}
