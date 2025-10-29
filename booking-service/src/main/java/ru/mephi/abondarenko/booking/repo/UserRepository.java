package ru.mephi.abondarenko.booking.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.abondarenko.booking.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}


