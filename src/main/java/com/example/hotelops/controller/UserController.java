package com.example.hotelops.controller;

import org.springframework.ui.Model;
import com.example.hotelops.model.User;
import com.example.hotelops.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.util.List;


//@ModelAttribute User user
//HTML → Controller

//Model model
//Controller → HTML

@Controller
    public class UserController{
        private final UserService userService;
         public UserController(UserService userService){
             this.userService=userService;
         }

         @GetMapping("/users/new")
    public String showUserForm(Model model , HttpSession session){
             User loggedInUser = (User) session.getAttribute("loggedInUser");

             if (loggedInUser == null)
                 return "redirect:/login";

             if(!"MANAGER".equals(loggedInUser.getRole()))
                 return "redirect:/requests";

             model.addAttribute("user" , new User());
             return "user-form";
         }

         @PostMapping("/users")
         //@ModelAttribute bcz we are getting the submitted form from Model
    public String saveUser(@ModelAttribute User user , HttpSession session){
             User loggedInUser = (User) session.getAttribute("loggedInUser");
             if(loggedInUser == null)
                 return "redirect:/login";
             if(!"MANAGER".equals(loggedInUser.getRole()))
                 return"redirect:/requests";
             if (user.getId()==null) {
                 userService.createUser(user);
             }
             else {
                 userService.updateUser(user);
             }
                     return "redirect:/users";
         }


         @GetMapping("/users" )
         //we use (Model model) when we want the user to send data to the model
    public String showUsers(Model model, HttpSession session){
             User loggedInUser =
                     (User) session.getAttribute("loggedInUser");
             if (loggedInUser == null){
                 return "redirect:/login";
             }
             if(!"MANAGER".equals(loggedInUser.getRole()))
                 return "redirect:/requests";

             List<User> users = userService.getAllUsers();
             model.addAttribute("users",users);
             return "users";
    }

    @GetMapping("/users/{id}/edit")
    public String showEditUserForm(@PathVariable Long id , Model model , HttpSession session){
             User loggedInUser = (User) session.getAttribute("loggedInUser");
             if (loggedInUser == null)
                 return "redirect:/login";
             if(!"MANAGER".equals(loggedInUser.getRole()))
                 return "redirect:/requests";
        User user = userService.getUserById(id);

        if (user == null) {
            return "redirect:/users";
        }

        user.setPassword("");
        model.addAttribute("user", user);

        return "user-form";}


    @PostMapping("/users/{id}/delete")
    public String deleteUser(
            @PathVariable Long id,
            HttpSession session) {

        User loggedInUser =
                (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null)
            return "redirect:/login";

        if (!"MANAGER".equals(loggedInUser.getRole()))
            return "redirect:/requests";

        if (loggedInUser.getId().equals(id)) {
            return "redirect:/users";
        }

        userService.deleteUser(id);

        return "redirect:/users";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginPage() {
             return "login";
    }


    @PostMapping("/login")
    public String login

        (
        @RequestParam String username,
        @RequestParam String password,
        HttpSession session
){
        User user = userService.getUserByUsername(username);

        if(user == null)
            return "login";
        boolean passwordCorrect = userService.passwordMatches(password,user.getPassword());
        if(!passwordCorrect)
            return "login";

        session.setAttribute("loggedInUser" , user);
        return "redirect:/requests";

    }
    @GetMapping("/logout")
             public String logout(HttpSession session){
    session.invalidate();
return "redirect:/login";
        }

}

