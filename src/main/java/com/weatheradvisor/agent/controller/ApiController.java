package com.weatheradvisor.agent.controller;

import com.weatheradvisor.agent.model.User;
import com.weatheradvisor.agent.repository.SearchHistoryRepository;
import com.weatheradvisor.agent.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private UserService userService;

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByUsername(username);
    }

    @PostMapping("/profile/update")
    public ResponseEntity<?> updateProfile(@RequestParam(value = "email", required = false) String email,
                                           @RequestParam(value = "password", required = false) String password) {
        User user = getCurrentUser();
        try {
            userService.updateProfile(user.getUsername(), email, password);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Profile updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/history/clear")
    @Transactional
    public ResponseEntity<?> clearSearchHistory() {
        User user = getCurrentUser();
        try {
            searchHistoryRepository.deleteByUser(user);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Search history cleared successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error clearing history: " + e.getMessage());
        }
    }
}
