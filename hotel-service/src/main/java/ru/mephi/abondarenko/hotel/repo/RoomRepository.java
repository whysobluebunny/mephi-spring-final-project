package ru.mephi.abondarenko.hotel.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.abondarenko.hotel.model.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {
}


