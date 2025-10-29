package ru.mephi.abondarenko.hotel.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.abondarenko.hotel.model.Hotel;

public interface HotelRepository extends JpaRepository<Hotel, Long> {
}


