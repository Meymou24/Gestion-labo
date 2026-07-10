package com.example.Gestion.Laboratoire.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import com.example.Gestion.Laboratoire.repositories.UserRepository;
import com.example.Gestion.Laboratoire.entities.User;

@Service
public class UserService { 
     private final UserRepository userRepository;
     private final PasswordEncoder passwordEncoder;
    public UserService( UserRepository  userRepository,PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
    } 
    public User addUser(User user){
        user.setEmail(user.getEmail().trim().toLowerCase());
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Cet email est déjà utilisé.");
        }
        String passwordCrypte=passwordEncoder.encode(user.getPassword());
        user.setPassword(passwordCrypte);
        User saved = userRepository.save(user);
        saved.setPassword(null);
        return saved;
    }
    public User login(String email,String password){
        User user=userRepository.findByEmail(email.trim().toLowerCase())
        .orElseThrow(()-> new RuntimeException("Email ou mot de passe incorrect."));
    if (passwordEncoder.matches(password, user.getPassword())) {
        user.setPassword(null);
        return user;
    } else {
        throw new RuntimeException("Email ou mot de passe incorrect.");
    }
    }
    public User resetPassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Aucun compte trouvé avec cet email."));
        user.setPassword(passwordEncoder.encode(newPassword));
        User saved = userRepository.save(user);
        saved.setPassword(null);
        return saved;
    }
    public Optional<User> findByEmail(String email){
        return userRepository.findByEmail(email);
    }
    public List<User> findAll(){
        return userRepository.findAll().stream().peek(u -> u.setPassword(null)).toList();
    } 
    public User updateUser(Long id, User newUser){
        return userRepository.findById(id).map(
            oldUser -> {
                oldUser.setNom(newUser.getNom());
                oldUser.setEmail(newUser.getEmail());
                oldUser.setPassword(newUser.getPassword());
                oldUser.setRole(newUser.getRole());
                return userRepository.save(oldUser);
            }
        ).orElseThrow(() -> new RuntimeException("Utulisateur Non trouvee avec l'id : " + id));
    }
    public void delete(Long id){
        userRepository.deleteById(id);
    } 


}
