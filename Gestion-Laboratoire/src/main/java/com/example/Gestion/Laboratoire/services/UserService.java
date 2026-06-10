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
        String passwordCrypte=passwordEncoder.encode(user.getPassword());
        user.setPassword(passwordCrypte);
        return userRepository.save(user);
    } 
    public User login(String email,String password){
        User user=userRepository.findByEmail(email)
        .orElseThrow(()-> new RuntimeException("Email incorrecte "));
    if (passwordEncoder.matches(password, user.getPassword())) {
        return user;
    } else {
        throw new RuntimeException("Email ou mot de passe incorrect.");
    }
    }
    public Optional<User> findByEmail(String email){
        return userRepository.findByEmail(email);
    }
    public List<User> findAll(){
        return userRepository.findAll();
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
