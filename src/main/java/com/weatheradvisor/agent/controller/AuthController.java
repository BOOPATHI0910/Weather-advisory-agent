package com.weatheradvisor.agent.controller;

import com.weatheradvisor.agent.dto.LoginRequest;
import com.weatheradvisor.agent.dto.RegisterRequest;
import com.weatheradvisor.agent.model.User;
import com.weatheradvisor.agent.security.JwtUtil;
import com.weatheradvisor.agent.service.UserService;
import com.weatheradvisor.agent.util.Constants;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "login";
    }

    @PostMapping("/auth/login")
    public String loginUser(@Valid @ModelAttribute("loginRequest") LoginRequest loginRequest, 
                            BindingResult bindingResult, 
                            HttpServletResponse response, 
                            Model model) {
        if (bindingResult.hasErrors()) {
            return "login";
        }

        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(), loginRequest.getPassword()
            ));

            UserDetails userDetails = userService.loadUserByUsername(loginRequest.getUsername());
            String token = jwtUtil.generateToken(userDetails);

            // Add JWT token to Cookie
            Cookie jwtCookie = new Cookie(Constants.JWT_COOKIE_NAME, token);
            jwtCookie.setHttpOnly(true);
            jwtCookie.setPath("/");
            // Keep active for 24 hours
            jwtCookie.setMaxAge(86400);
            response.addCookie(jwtCookie);

            return "redirect:/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", "Invalid username or password");
            return "login";
        }
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    @PostMapping("/auth/register")
    public String registerUser(@Valid @ModelAttribute("registerRequest") RegisterRequest registerRequest, 
                               BindingResult bindingResult, 
                               Model model) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.registerUser(registerRequest);
            return "redirect:/login?registered=true";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }
}
