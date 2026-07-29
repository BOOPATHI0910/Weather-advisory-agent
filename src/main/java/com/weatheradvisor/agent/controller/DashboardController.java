package com.weatheradvisor.agent.controller;

import com.weatheradvisor.agent.model.User;
import com.weatheradvisor.agent.repository.AlertLogRepository;
import com.weatheradvisor.agent.repository.FavoriteRepository;
import com.weatheradvisor.agent.repository.SearchHistoryRepository;
import com.weatheradvisor.agent.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    @Autowired
    private AlertLogRepository alertLogRepository;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByUsername(username);
    }

    private void populateUserHeader(Model model, User user) {
        model.addAttribute("user", user);
        model.addAttribute("isAdmin", "ADMIN".equalsIgnoreCase(user.getRole()));
    }

    @GetMapping("/")
    public String index() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User user = getCurrentUser();
        populateUserHeader(model, user);
        
        // Add user records
        model.addAttribute("favorites", favoriteRepository.findByUser(user));
        model.addAttribute("recentSearches", searchHistoryRepository.findTop10ByUserOrderBySearchedAtDesc(user));
        model.addAttribute("alerts", alertLogRepository.findTop20ByUserOrderByTriggeredAtDesc(user));
        
        return "dashboard";
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        User user = getCurrentUser();
        populateUserHeader(model, user);
        return "profile";
    }

    @GetMapping("/history")
    public String history(Model model) {
        User user = getCurrentUser();
        populateUserHeader(model, user);
        model.addAttribute("historyList", searchHistoryRepository.findByUserOrderBySearchedAtDesc(user));
        return "history";
    }

    @GetMapping("/favorites")
    public String favorites(Model model) {
        User user = getCurrentUser();
        populateUserHeader(model, user);
        model.addAttribute("favoritesList", favoriteRepository.findByUser(user));
        return "favorites";
    }

    @GetMapping("/alerts")
    public String alerts(Model model) {
        User user = getCurrentUser();
        populateUserHeader(model, user);
        model.addAttribute("alertsList", alertLogRepository.findByUserOrderByTriggeredAtDesc(user));
        return "alerts";
    }
}
