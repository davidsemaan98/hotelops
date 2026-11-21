package com.example.hotelops.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.hotelops.model.User;

import java.util.List;

public interface UserRepository extends JpaRepository <User , Long> {
    User findByUsername(String username);
    User findByFullName(String fullName);
    List<User> findByRoleAndDepartment(String role, String department);
    List<User> findByRole(String role);
}
