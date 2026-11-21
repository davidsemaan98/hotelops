package com.example.hotelops.service;


import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.example.hotelops.model.User;
import com.example.hotelops.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service

public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();


    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {

        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);

        return userRepository.save(user);
    }

    public User updateUser(User user) {

        User existingUser = userRepository.findById(user.getId()).orElse(null);

        if (existingUser != null) {

            existingUser.setUsername(user.getUsername());
            existingUser.setFullName(user.getFullName());
            existingUser.setRole(user.getRole());
            existingUser.setDepartment(user.getDepartment());

            return userRepository.save(existingUser);
        }

        return null;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public boolean passwordMatches(String enteredPassword, String storedPassword) {
        return passwordEncoder.matches(enteredPassword, storedPassword);
    }

    public User getUserByFullName(String fullName) {
        return userRepository.findByFullName(fullName);
    }
    public List<User> getStaffByDepartment(String department) {
        return userRepository.findByRoleAndDepartment("STAFF", department);
    }
    public List<User> getAllStaff() {
        return userRepository.findByRole("STAFF");
    }
}
