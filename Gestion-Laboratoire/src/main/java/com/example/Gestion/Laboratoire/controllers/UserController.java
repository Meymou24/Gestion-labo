package com.example.Gestion.Laboratoire.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Gestion.Laboratoire.dto.AuthResponse;
import com.example.Gestion.Laboratoire.entities.User;
import com.example.Gestion.Laboratoire.security.JwtService;
import com.example.Gestion.Laboratoire.services.UserService;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final JwtService jwtService;

    public UserController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping
    public AuthResponse createUser(@RequestBody User user) {
        User saved = userService.addUser(user);
        String token = jwtService.generateToken(saved.getEmail());
        return new AuthResponse(token, saved);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody User loginRequest) {
        User user = userService.login(loginRequest.getEmail(), loginRequest.getPassword());
        String token = jwtService.generateToken(user.getEmail());
        return new AuthResponse(token, user);
    }

    @PostMapping("/reset-password")
    public AuthResponse resetPassword(@RequestBody User request) {
        User user = userService.resetPassword(request.getEmail(), request.getPassword());
        String token = jwtService.generateToken(user.getEmail());
        return new AuthResponse(token, user);
    }

    @GetMapping
    public List<User> getUsers() {
        return userService.findAll();
    }

    @GetMapping("/email/{email}")
    public User getByEmail(@PathVariable String email) {
        return userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable avec l'email : " + email));
    }

    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User user) {
        return userService.updateUser(id, user);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }
}
