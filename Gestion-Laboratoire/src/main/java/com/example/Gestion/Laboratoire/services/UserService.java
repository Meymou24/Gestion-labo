package com.example.Gestion.Laboratoire.services;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import com.example.Gestion.Laboratoire.repositories.UserRepository;
import com.example.Gestion.Laboratoire.entities.User;

@Service
public class UserService { 
     private final UserRepository userRepository;
    public UserService( UserRepository  userRepository){
        this.userRepository=userRepository;
    } 
    public User addUser(User user){
        return userRepository.save(user);
    }
    public Optional<User> findByEmail(String email){
        return userRepository.findByEmail(email);
    }
    public List<User> findAll(){
        return userRepository.findAll();
    }
}
