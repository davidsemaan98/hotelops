package com.example.hotelops.service;

import com.example.hotelops.model.HotelRequest;
import com.example.hotelops.repository.HotelRequestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service

public class HotelRequestService {
    // we are connecting the repository to the service
//service uses repository and tells him what to do and repository talks to database
    private final HotelRequestRepository hotelRequestRepository;
    public HotelRequestService( HotelRequestRepository hotelRequestRepository){
        this.hotelRequestRepository = hotelRequestRepository;
    }
    public HotelRequest createRequest(HotelRequest hotelRequest){
        hotelRequest.setCreatedAt(LocalDateTime.now());
        return hotelRequestRepository.save(hotelRequest);
    }

    public List<HotelRequest> getAllRequests() {
        return hotelRequestRepository.findAll();
    }

    public HotelRequest getRequestById(Long id){
        return hotelRequestRepository.findById(id).orElse(null);
    }

    public void updateRequestStatus(Long id , String status){
        HotelRequest hotelRequest = getRequestById(id);

        if (hotelRequest != null){
            hotelRequest.setStatus(status);

            if (status.equals("IN_PROGRESS") && hotelRequest.getInProgressAt() == null) {
                hotelRequest.setInProgressAt(LocalDateTime.now());
            }
            if(status.equals("COMPLETED") && hotelRequest.getCompletedAt() == null) {
                hotelRequest.setCompletedAt(LocalDateTime.now());
            }
            hotelRequestRepository.save(hotelRequest);

        }
    }
    public void assignRequest(Long id , String assignedTo){
        HotelRequest hotelRequest = getRequestById(id);

        if (hotelRequest != null) {
            hotelRequest.setAssignedTo(assignedTo);
            hotelRequestRepository.save(hotelRequest);
        }
    }
    public List <HotelRequest> getRequestByAssignedTo (String assignedTo){
        return hotelRequestRepository.findByAssignedTo(assignedTo);
    }
    public List <HotelRequest> getRequestByDepartment (String department){
        return hotelRequestRepository.findByDepartment(department);
    }
    public List<HotelRequest> getRequestsByRoomNumber(String roomNumber) {
        return hotelRequestRepository.findByRoomNumberOrderByCreatedAtDesc(roomNumber);
    }
    public void deleteRequest(Long id) {
        hotelRequestRepository.deleteById(id);
    }

}
