package com.meetingroom.repository;

import com.meetingroom.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
    Boolean existsByUsername(String username);
    Boolean existsByPhone(String phone);
    Boolean existsByUsernameAndUserIdNot(String username, Integer userId);
    Boolean existsByPhoneAndUserIdNot(String phone, Integer userId);
}