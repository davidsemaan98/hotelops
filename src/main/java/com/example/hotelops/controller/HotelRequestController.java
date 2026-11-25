package com.example.hotelops.controller;

import java.time.LocalDateTime;
import java.util.List;

import com.example.hotelops.model.Room;
import com.example.hotelops.model.User;
import com.example.hotelops.service.RoomService;
import jakarta.servlet.http.HttpSession;
import com.example.hotelops.model.HotelRequest;
import com.example.hotelops.service.HotelRequestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.hotelops.service.UserService;
@Controller
public class HotelRequestController {
    private final HotelRequestService hotelRequestService;
    private final RoomService roomService;
    private final UserService userService;
    public HotelRequestController (HotelRequestService hotelRequestService , RoomService roomService , UserService userService) {
        this.hotelRequestService = hotelRequestService;
        this.roomService = roomService;
        this.userService = userService;
    }

    //show the list of the saved requests
    // When the browser opens /requests, run the method below
    @GetMapping("/requests")
    public String showRequests(Model model, HttpSession session) {

        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        String role = loggedInUser.getRole();
        model.addAttribute("role", role);
        model.addAttribute("loggedInUser", loggedInUser);

        List<HotelRequest> requests;

        if ("STAFF".equals(role)) {

            requests =
                    hotelRequestService.getRequestByAssignedTo(
                            loggedInUser.getFullName()
                    );

        } else if ("SUPERVISOR".equals(role)) {

            requests =
                    hotelRequestService.getRequestByDepartment(
                            loggedInUser.getDepartment()
                    );

        } else {

            requests = hotelRequestService.getAllRequests();
        }

        List<HotelRequest> activeRequests =
                requests.stream()
                        .filter(request -> !"COMPLETED".equals(request.getStatus()))
                        .toList();

        List<HotelRequest> completedRequests =
                requests.stream()
                        .filter(request -> "COMPLETED".equals(request.getStatus()))
                        .toList();

        model.addAttribute("activeRequests", activeRequests);
        model.addAttribute("completedRequests", completedRequests);
        model.addAttribute("staffUsers", userService.getAllStaff());
        return "requests";
    }

//show the empty form
@GetMapping("/requests/new")
public String showRequestForm(
        Model model,
        HttpSession session) {

    User loggedInUser =
            (User) session.getAttribute("loggedInUser");

    if (loggedInUser == null) {
        return "redirect:/login";
    }

    if (!"MANAGER".equals(loggedInUser.getRole())
            && !"RECEPTIONIST".equals(loggedInUser.getRole())) {
        return "redirect:/requests";
    }

    model.addAttribute("hotelRequest", new HotelRequest());

    return "request-form";
}

    //receive the filled form and save it
    @PostMapping("/requests")
    public String createRequest(
            @Valid @ModelAttribute HotelRequest hotelRequest,
            BindingResult bindingResult,
            HttpSession session) {

        User loggedInUser =
                (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (!"MANAGER".equals(loggedInUser.getRole())
                && !"RECEPTIONIST".equals(loggedInUser.getRole())) {
            return "redirect:/requests";
        }

        if (bindingResult.hasErrors()) {
            return "request-form";
        }

        hotelRequest.setStatus("NEW");

        hotelRequestService.createRequest(hotelRequest);

        return "redirect:/requests";
    }
    @PostMapping("/requests/{id}/status")
    public String updateRequestStatus(
            @PathVariable Long id,
            @RequestParam String status,
            HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if(loggedInUser == null)
            return "redirect:/login";
        if ("RECEPTIONIST".equals(loggedInUser.getRole()))
            return "redirect:/requests";
        hotelRequestService.updateRequestStatus(id , status);
        return "redirect:/requests";
    }
    @PostMapping("/requests/{id}/assign")
    public String assignRequest(
            @PathVariable Long id,
            @RequestParam String assignedTo,
            HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null)
            return "redirect:/login";
        if (!"MANAGER".equals(loggedInUser.getRole()) && !"SUPERVISOR".equals(loggedInUser.getRole()))
            return "redirect:/requests";
        HotelRequest hotelRequest  = hotelRequestService.getRequestById(id);
        if("SUPERVISOR".equals(loggedInUser.getRole())
                && !hotelRequest.getDepartment().equals(loggedInUser.getDepartment()))
         return "redirect:/requests";
        User assignedUser =
                userService.getUserByFullName(assignedTo);

        if (assignedUser == null)
            return "redirect:/requests";

        if (!hotelRequest.getDepartment().equals(assignedUser.getDepartment()))
            return "redirect:/requests";
        hotelRequestService.assignRequest(id,assignedTo);
        return "redirect:/requests";
    }
    @GetMapping("/guest/request")
    public String showGuestRequestPage(
            Model model,
            HttpSession session) {

        LocalDateTime guestAccessExpiresAt =
                (LocalDateTime) session.getAttribute("guestAccessExpiresAt");

        if (guestAccessExpiresAt == null ||
                LocalDateTime.now().isAfter(guestAccessExpiresAt)) {

            session.removeAttribute("guestRoomNumber");
            session.removeAttribute("guestAccessExpiresAt");

            model.addAttribute(
                    "error",
                    "Guest access has expired. Please scan the room QR code again."
            );

            return "guest-access";
        }

        String roomNumber =
                (String) session.getAttribute("guestRoomNumber");

        if (roomNumber == null) {
            model.addAttribute(
                    "roomNumber",
                    "No room linked to this session"
            );
        } else {
            model.addAttribute(
                    "roomNumber",
                    "Room " + roomNumber
            );
        }

        List<HotelRequest> guestRequests =
                hotelRequestService.getRequestsByRoomNumber(roomNumber);

        List<HotelRequest> activeGuestRequests =
                guestRequests.stream()
                        .filter(request ->
                                !"COMPLETED".equals(request.getStatus()))
                        .toList();

        List<HotelRequest> completedGuestRequests =
                guestRequests.stream()
                        .filter(request ->
                                "COMPLETED".equals(request.getStatus()))
                        .toList();

        model.addAttribute(
                "activeGuestRequests",
                activeGuestRequests
        );

        model.addAttribute(
                "completedGuestRequests",
                completedGuestRequests
        );

        model.addAttribute(
                "guestRequests",
                guestRequests
        );

        return "guest-request-form";
    }
    @GetMapping("/guest/access")
    public String linkGuestRoom(
            @RequestParam(name = "code", required = false) String code,
            HttpSession session,
            Model model) {

        Room room = roomService.getRoomByAccessCode(code);

        if (room == null) {
            model.addAttribute("error", "Invalid guest access code");
            return "guest-access";
        }

        session.setAttribute("guestRoomNumber", room.getRoomNumber());
        session.setAttribute(
                "guestAccessExpiresAt",
                LocalDateTime.now().plusHours(5)
        );

        return "redirect:/guest/request";
    }

    @PostMapping("/guest/request")
    public String submitGuestRequest(
            @RequestParam String description,
            @RequestParam String requestType,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        LocalDateTime guestAccessExpiresAt =
                (LocalDateTime) session.getAttribute("guestAccessExpiresAt");

        if (guestAccessExpiresAt == null ||
                LocalDateTime.now().isAfter(guestAccessExpiresAt)) {

            session.removeAttribute("guestRoomNumber");
            session.removeAttribute("guestAccessExpiresAt");

            model.addAttribute(
                    "error",
                    "Guest access has expired. Please scan the room QR code again."
            );

            return "guest-access";
        }

        String roomNumber =
                (String) session.getAttribute("guestRoomNumber");

        if (roomNumber == null) {
            model.addAttribute(
                    "roomNumber",
                    "No room linked To this session"
            );
            return "guest-request-form";
        }

        model.addAttribute(
                "roomNumber",
                "Room " + roomNumber
        );

        if (description.isBlank()) {
            model.addAttribute(
                    "submittedDescription",
                    "Please describe what you need."
            );
            return "guest-request-form";
        }

        HotelRequest request = new HotelRequest();

        request.setRoomNumber(roomNumber);
        request.setRequestType(requestType);
        request.setDescription(description);

        switch (requestType) {

            case "Towels":
            case "Pillows":
            case "Bed Sheets":
            case "Duvet/Blanket":
            case "Housekeeping":
                request.setDepartment("Housekeeping");
                break;

            case "Maintenance":
                request.setDepartment("Maintenance");
                break;

            case "Minibar":
                request.setDepartment("Minibar");
                break;

            case "In-room Dining":
                request.setDepartment("Room Service");
                break;

            case "Luggage Assistance":
                request.setDepartment("Front Office");
                break;

            default:
                request.setDepartment("Front Office");
                break;
        }

        request.setStatus("NEW");

        hotelRequestService.createRequest(request);

        redirectAttributes.addFlashAttribute(
                "submittedDescription",
                "Request sent successfully for Room "
                        + roomNumber
                        + " - "
                        + requestType
        );

        return "redirect:/guest/request";
    }
    @PostMapping("/requests/{id}/delete")
    public String deleteRequest(
            @PathVariable Long id,
            HttpSession session) {

        User loggedInUser =
                (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (!"MANAGER".equals(loggedInUser.getRole())) {
            return "redirect:/requests";
        }

        hotelRequestService.deleteRequest(id);

        return "redirect:/requests";
    }
}

