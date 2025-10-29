package ru.mephi.abondarenko.booking.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.abondarenko.booking.model.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByRequestId(String requestId);

    List<Booking> findByUserId(Long userId);
}


