package com.example.hotelops.repository;

import com.example.hotelops.model.HotelRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

//inherit ready-made database functions
public interface HotelRequestRepository extends JpaRepository<HotelRequest,Long> {
    //Spring Data JPA understands method names following a pattern:
    //findBy + FieldName
    List<HotelRequest> findByAssignedTo (String assignedTo);
    List<HotelRequest> findByDepartment (String department);
    List<HotelRequest> findByRoomNumberOrderByCreatedAtDesc(String roomNumber);

}