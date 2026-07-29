package com.weatheradvisor.agent.controller;

import com.weatheradvisor.agent.model.User;
import com.weatheradvisor.agent.repository.ApiLogRepository;
import com.weatheradvisor.agent.repository.SearchHistoryRepository;
import com.weatheradvisor.agent.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

//import java.util.HashMap;
import java.util.List;
//import java.util.Map;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    @Autowired
    private ApiLogRepository apiLogRepository;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByUsername(username);
    }

    @GetMapping("")
    public String index() {
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User adminUser = getCurrentUser();
        model.addAttribute("user", adminUser);
        model.addAttribute("isAdmin", true);

        // Core Admin Stats
        model.addAttribute("totalUsers", userService.getUserCount());
        model.addAttribute("totalSearches", searchHistoryRepository.count());
        model.addAttribute("totalApiRequests", apiLogRepository.count());

        // Dynamic System Health Data
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory() / (1024 * 1024);
        long allocatedMemory = runtime.totalMemory() / (1024 * 1024);
        long freeMemory = runtime.freeMemory() / (1024 * 1024);
        long usedMemory = allocatedMemory - freeMemory;
        
        model.addAttribute("usedMemory", usedMemory);
        model.addAttribute("totalMemory", maxMemory);
        model.addAttribute("activeThreads", Thread.activeCount());

       // Users lists
List<User> users = userService.getAllUsers();

System.out.println("========== USERS ==========");
System.out.println("Total users = " + users.size());

for (User u : users) {
    System.out.println(
            u.getId() + " | " +
            u.getUsername() + " | " +
            u.getEmail() + " | " +
            u.getRole()
    );
}

model.addAttribute("usersList", users);
// API Log details
model.addAttribute(
        "apiSummary",
        apiLogRepository.findApiUsageStats()
);

// Search stats
model.addAttribute(
        "topSearches",
        searchHistoryRepository.findTopSearchedCities()
);

        return "admin";
    }

    @PostMapping("/user/delete/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteUser(@PathVariable("id") Long id) {
        User adminUser = getCurrentUser();
        
        // Prevent deleting oneself
        if (adminUser.getId().equals(id)) {
            return ResponseEntity.badRequest().body("You cannot delete your own admin account.");
        }

        try {
            userService.deleteUser(id);
            return ResponseEntity.ok("User deleted successfully.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error deleting user: " + e.getMessage());
        }
    }
}
