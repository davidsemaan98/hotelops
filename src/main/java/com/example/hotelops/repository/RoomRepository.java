package com.example.hotelops.repository;

import com.example.hotelops.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {

    Room findByAccessCode(String accessCode);
}