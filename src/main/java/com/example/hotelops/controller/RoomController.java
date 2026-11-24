package com.example.hotelops.controller;

import com.example.hotelops.model.Room;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import com.example.hotelops.service.RoomService;
import com.example.hotelops.service.QrCodeService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Base64;
import com.google.zxing.WriterException;
import java.io.IOException;
import org.springframework.web.bind.annotation.PathVariable;
import com.example.hotelops.model.User;
import jakarta.servlet.http.HttpSession;

@Controller
public class RoomController {
    private final RoomService roomService;
    private final QrCodeService qrCodeService;
    public RoomController(
            RoomService roomService,
            QrCodeService qrCodeService) {

        this.roomService = roomService;
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/rooms/new")
    public String showNewRoomPage(
            Model model,
            HttpSession session) {

        User loggedInUser =
                (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (!"MANAGER".equals(loggedInUser.getRole())) {
            return "redirect:/requests";
        }

        model.addAttribute("room", new Room());

        return "new-room";
    }

    @PostMapping("/rooms")
    public String createRoom(
            @ModelAttribute Room room,
            Model model,
            HttpServletRequest request,
            HttpSession session)
            throws WriterException, IOException {
        User loggedInUser =
                (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (!"MANAGER".equals(loggedInUser.getRole())) {
            return "redirect:/requests";
        }

        Room savedRoom = roomService.createRoom(room);

        //request.getScheme()
        //
        //returns:
        //http

        //request.getServerName()
        //
        //returns:
        //192.168.1.20
        //request.getServerPort()
        //
        //returns:
        //8080
        //
        //Then we add:
        //savedRoom.getAccessCode()
        //So HotelOps builds something like:
        //http://192.168.1.20:8080/guest/access?code=73f2c9...
        //
        //That is the exact URL we eventually put inside the QR.
        String guestUrl =
                "https://hotelops-demo.up.railway.app" +
                        "/guest/access?code=" +
                        savedRoom.getAccessCode();
        byte[] qrCodeBytes = qrCodeService.generateQrCode(guestUrl);

        String qrCodeBase64 = Base64.getEncoder().encodeToString(qrCodeBytes);

        model.addAttribute("qrCode", qrCodeBase64);
        model.addAttribute("room", savedRoom);
        model.addAttribute("guestUrl", guestUrl);

        return "room-created";
    }
    @GetMapping("/rooms")
    public String showRooms(
            Model model,
            HttpSession session) {

        User loggedInUser =
                (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (!"MANAGER".equals(loggedInUser.getRole())) {
            return "redirect:/requests";
        }

        model.addAttribute("rooms", roomService.getAllRooms());

        return "rooms";
    }
    @GetMapping("/rooms/{id}")
    public String showRoom(
            @PathVariable Long id,
            Model model,
            HttpServletRequest request,
            HttpSession session)
            throws WriterException, IOException {
        User loggedInUser =
                (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (!"MANAGER".equals(loggedInUser.getRole())) {
            return "redirect:/requests";
        }

        Room room = roomService.getRoomById(id);

        if (room == null) {
            return "redirect:/rooms";
        }

        String guestUrl =
                "https://hotelops-demo.up.railway.app" +
                        "/guest/access?code=" +
                        room.getAccessCode();

        model.addAttribute("room", room);
        model.addAttribute("guestUrl", guestUrl);
        byte[] qrCodeBytes = qrCodeService.generateQrCode(guestUrl);

        String qrCodeBase64 =
                Base64.getEncoder().encodeToString(qrCodeBytes);
        model.addAttribute("qrCode", qrCodeBase64);
        return "room-details";
    }

}