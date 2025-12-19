package ru.coursework.tvchanel.web;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.coursework.tvchanel.service.ChannelService;
import ru.coursework.tvchanel.service.ExpenseService;
import ru.coursework.tvchanel.service.FinanceService;
import ru.coursework.tvchanel.service.ProgramService;
import ru.coursework.tvchanel.model.Expense;

import java.time.LocalDate;
import java.math.BigDecimal;

@Controller
@RequestMapping("/finance")
public class FinanceController {

    private final FinanceService financeService;
    private final ChannelService channelService;
    private final ProgramService programService;
    private final ExpenseService expenseService;

    public FinanceController(FinanceService financeService,
                             ChannelService channelService,
                             ProgramService programService,
                             ExpenseService expenseService) {
        this.financeService = financeService;
        this.channelService = channelService;
        this.programService = programService;
        this.expenseService = expenseService;
    }

    @GetMapping
    public String finance(@RequestParam(value = "from", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate from,
                          @RequestParam(value = "to", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate to,
                          @RequestParam(value = "channelId", required = false) Long channelId,
                          Model model) {
        FinanceService.FinanceSnapshot snapshot = financeService.calculate(from, to, channelId);
        model.addAttribute("snapshot", snapshot);
        model.addAttribute("channels", channelService.findAll());
        model.addAttribute("channelId", channelId);
        model.addAttribute("programs", programService.findAll());
        model.addAttribute("expenseForm", new ExpenseForm());
        return "finance/index";
    }

    @PostMapping("/expenses")
    public String addExpense(@ModelAttribute ExpenseForm expenseForm) {
        Expense expense = new Expense();
        expense.setDate(expenseForm.getDate() != null ? expenseForm.getDate() : LocalDate.now());
        expense.setTitle(expenseForm.getTitle());
        expense.setCategory(expenseForm.getCategory());
        expense.setAmount(expenseForm.getAmount());
        if (expenseForm.getChannelId() != null) {
            channelService.findById(expenseForm.getChannelId()).ifPresent(expense::setChannel);
        }
        if (expenseForm.getProgramId() != null) {
            programService.findById(expenseForm.getProgramId()).ifPresent(expense::setProgram);
        }
        expenseService.save(expense);
        return "redirect:/finance";
    }

    @PostMapping("/expenses/{id}/delete")
    public String deleteExpense(@PathVariable Long id) {
        expenseService.delete(id);
        return "redirect:/finance";
    }

    public static class ExpenseForm {
        private LocalDate date;
        private String title;
        private String category;
        private BigDecimal amount;
        private Long channelId;
        private Long programId;

        public LocalDate getDate() {
            return date;
        }

        public void setDate(LocalDate date) {
            this.date = date;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public Long getChannelId() {
            return channelId;
        }

        public void setChannelId(Long channelId) {
            this.channelId = channelId;
        }

        public Long getProgramId() {
            return programId;
        }

        public void setProgramId(Long programId) {
            this.programId = programId;
        }
    }
}
