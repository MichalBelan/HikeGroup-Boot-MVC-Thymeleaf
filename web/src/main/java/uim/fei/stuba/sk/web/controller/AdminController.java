package uim.fei.stuba.sk.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uim.fei.stuba.sk.web.service.ClubService;
import uim.fei.stuba.sk.web.service.EventService;
import uim.fei.stuba.sk.web.service.UserService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ClubService clubService;
    private final EventService eventService;
    private final UserService userService;

    public AdminController(ClubService clubService, EventService eventService, UserService userService) {
        this.clubService = clubService;
        this.eventService = eventService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("clubs", clubService.findAllClubs());
        model.addAttribute("events", eventService.findAllEvents());
        return "admin/dashboard";
    }

    // Club Management
    @GetMapping("/clubs")
    public String clubsManagement(Model model) {
        model.addAttribute("clubs", clubService.findAllClubs());
        return "admin/clubs";
    }

    @GetMapping("/clubs/delete/{id}")
    public String deleteClub(@PathVariable Long id) {
        clubService.deleteClub(id);
        return "redirect:/admin/clubs?success";
    }

    // Event Management
    @GetMapping("/events")
    public String eventsManagement(Model model) {
        model.addAttribute("events", eventService.findAllEvents());
        return "admin/events";
    }

    @GetMapping("/events/delete/{id}")
    public String deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return "redirect:/admin/events?success";
    }

    // Club-Event Overview
    @GetMapping("/overview")
    public String clubEventOverview(Model model) {
        model.addAttribute("clubs", clubService.findAllClubs());
        return "admin/overview";
    }
}