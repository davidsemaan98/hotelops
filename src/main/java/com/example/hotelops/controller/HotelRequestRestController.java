package com.example.hotelops.controller;
import jakarta.validation.Valid;
import com.example.hotelops.model.HotelRequest;
import com.example.hotelops.service.HotelRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PutMapping;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;

//@RestController usually returns data directly, such as JSON.
@RestController
public class HotelRequestRestController {
    private final HotelRequestService hotelRequestService;

    public HotelRequestRestController(HotelRequestService hotelRequestService) {
        this.hotelRequestService = hotelRequestService;

    }
    @GetMapping("/api/requests")
    public List<HotelRequest> getAllRequests() {
        return hotelRequestService.getAllRequests();
    }
    @GetMapping("/api/requests/{id}")
    public ResponseEntity<?> getRequestById(@PathVariable Long id){

        HotelRequest hotelRequest =
                hotelRequestService.getRequestById(id);

        if (hotelRequest == null) {
            return ResponseEntity
                    .status(404)
                    .body(Map.of("message", "Hotel request not found"));
        }

        return ResponseEntity.ok(hotelRequest);
    }
    @PostMapping("/api/requests")
    public ResponseEntity<HotelRequest> createRequest(
            @Valid @RequestBody HotelRequest hotelRequest) {

        hotelRequest.setStatus("NEW");

        HotelRequest savedRequest =
                hotelRequestService.createRequest(hotelRequest);

        return ResponseEntity.status(201).body(savedRequest);
    }
    @PutMapping("/api/requests/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        String status = body.get("status");

        if (status == null || status.isBlank()) {
            return ResponseEntity
                    .status(400)
                    .body(Map.of("message", "Status is required"));
        }

        HotelRequest hotelRequest =
                hotelRequestService.getRequestById(id);

        if (hotelRequest == null) {
            return ResponseEntity
                    .status(404)
                    .body(Map.of("message", "Hotel request not found"));
        }

        hotelRequestService.updateRequestStatus(id, status);

        return ResponseEntity.ok(
                hotelRequestService.getRequestById(id)
        );
    }
    @DeleteMapping("/api/requests/{id}")
    public ResponseEntity<?> deleteRequest(@PathVariable Long id) {

        HotelRequest hotelRequest =
                hotelRequestService.getRequestById(id);

        if (hotelRequest == null) {
            return ResponseEntity
                    .status(404)
                    .body(Map.of("message", "Hotel request not found"));
        }

        hotelRequestService.deleteRequest(id);

        return ResponseEntity.noContent().build();
    }
}