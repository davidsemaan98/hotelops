package com.example.hotelops.service;

import com.example.hotelops.model.Room;
import com.example.hotelops.repository.RoomRepository;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public Room getRoomByAccessCode(String accessCode) {
        return roomRepository.findByAccessCode(accessCode);
    }

    public Room createRoom(Room room) {
        String accessCode = UUID.randomUUID().toString();
        room.setAccessCode(accessCode);
        return roomRepository.save(room);
    }
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }
    public Room getRoomById(Long id) {
        return roomRepository.findById(id).orElse(null);
    }
}