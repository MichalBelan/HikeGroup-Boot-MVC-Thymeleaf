package uim.fei.stuba.sk.web.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import uim.fei.stuba.sk.web.dto.EventDto;
import uim.fei.stuba.sk.web.model.Event;
import uim.fei.stuba.sk.web.model.UserEntity;
import uim.fei.stuba.sk.web.security.SecurityUtil;
import uim.fei.stuba.sk.web.service.ClubService;
import uim.fei.stuba.sk.web.service.EventService;
import uim.fei.stuba.sk.web.service.UserService;


@Controller
public class EventController {
    private EventService eventService;
    private UserService userService;
    private ClubService clubService;

    @Autowired
    public EventController(EventService eventService, UserService userService) {
        this.userService = userService;
        this.eventService = eventService;
    }

    @GetMapping("/events")
    public String eventList(Model model, @RequestParam(defaultValue = "0") int page) {
        UserEntity user = new UserEntity();
        Page<EventDto> eventsPage = eventService.findAllEvents(page, 2);
        String username = SecurityUtil.getSessionUser();
        if(username != null) {
            user = userService.findByUsername(username);
            model.addAttribute("user", user);
        }

        model.addAttribute("user", user);
        model.addAttribute("events", eventsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", eventsPage.getTotalPages());
        model.addAttribute("totalItems", eventsPage.getTotalElements());
        model.addAttribute("hasNext", eventsPage.hasNext());
        model.addAttribute("hasPrevious", eventsPage.hasPrevious());
        return "events-list";
    }

    @GetMapping("/events/{eventId}")
    public String viewEvent(@PathVariable("eventId") Long eventId, Model model) {
        UserEntity user = new UserEntity();
        EventDto eventDto = eventService.findByEventId(eventId);
        String username = SecurityUtil.getSessionUser();

        if (username != null) {
            user = userService.findByUsername(username);
            model.addAttribute("user", user);
        }

        // Výpočet maxElevation pre graf
        Double maxElevation = null;
        String elevationData = eventDto.getElevationData();

        if (elevationData != null && !elevationData.trim().isEmpty()) {
            try {
                String[] elevations = elevationData.split(",");
                double max = 0;
                for (String elevation : elevations) {
                    try {
                        double val = Double.parseDouble(elevation.trim());
                        if (val > max) {
                            max = val;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid elevation value: " + elevation);
                    }
                }
                if (max > 0) {
                    maxElevation = max;
                }
            } catch (Exception e) {
                System.out.println("Error processing elevation data: " + e.getMessage());
            }
        }

        model.addAttribute("maxElevation", maxElevation);
        model.addAttribute("club", eventDto.getClub());
        model.addAttribute("user", user);
        model.addAttribute("event", eventDto);

        return "events-detail";
    }


    @GetMapping("/events/{clubId}/new")
    public String createEventForm(@PathVariable("clubId") Long clubId, Model model) {
        Event event = new Event();
        model.addAttribute("clubId", clubId);
        model.addAttribute("event", event);
        return "events-create";
    }

    @GetMapping("/events/{eventId}/edit")
    public String editEventForm(@PathVariable("eventId") Long eventId, Model model) {
        EventDto event = eventService.findByEventId(eventId);
        model.addAttribute("event", event);
        return "events-edit";
    }

    @PostMapping("/events/{clubId}")
    public String createEvent(@PathVariable("clubId") Long clubId,
                              @Valid @ModelAttribute("event") EventDto eventDto,
                              BindingResult result,
                              Model model) {
        if(result.hasErrors()) {
            model.addAttribute("event", eventDto);
            model.addAttribute("clubId", clubId);
            return "events-create";
        }
        eventService.createEvent(clubId, eventDto);
        return "redirect:/clubs/" + clubId;
    }

    @PostMapping("/events/{eventId}/edit")
    public String updateEvent(@PathVariable("eventId") Long eventId,
                              @Valid @ModelAttribute("event") EventDto event,
                              BindingResult result, Model model) {
        if(result.hasErrors()) {
            model.addAttribute("event", event);
            return "events-edit";
        }
        EventDto eventDto = eventService.findByEventId(eventId);
        event.setId(eventId);
        event.setClub(eventDto.getClub());
        eventService.updateEvent(event);
        return "redirect:/events/" + eventId;
    }

    @GetMapping("/events/{eventId}/delete")
    public String deleteEvent(@PathVariable("eventId") long eventId) {
        eventService.deleteEvent(eventId);
        return "redirect:/events";
    }
}
