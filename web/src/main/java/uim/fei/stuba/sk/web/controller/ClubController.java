package uim.fei.stuba.sk.web.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import uim.fei.stuba.sk.web.dto.ClubDto;
import uim.fei.stuba.sk.web.dto.EventDto;
import uim.fei.stuba.sk.web.model.Club;
import uim.fei.stuba.sk.web.model.UserEntity;
import uim.fei.stuba.sk.web.security.SecurityUtil;
import uim.fei.stuba.sk.web.service.ClubService;
import uim.fei.stuba.sk.web.service.EventService;
import uim.fei.stuba.sk.web.service.UserService;

import java.util.List;

@Controller
public class ClubController {
    private ClubService clubService;
    private UserService userService;
    private EventService eventService;

    @Autowired
    public ClubController(ClubService clubService, UserService userService,EventService eventService) {
        this.userService = userService;
        this.clubService = clubService;
        this.eventService = eventService;
    }

    @GetMapping("/clubs")
    public String listClubs(Model model, @RequestParam(defaultValue = "0") int page) {
        UserEntity user = new UserEntity();
        Page<ClubDto> clubsPage = clubService.findAllClubs(page, 3);
        String username = SecurityUtil.getSessionUser();
        if(username != null) {
            user = userService.findByUsername(username);
            model.addAttribute("user", user);
        }

        model.addAttribute("user", user);
        model.addAttribute("clubs", clubsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", clubsPage.getTotalPages());
        model.addAttribute("totalItems", clubsPage.getTotalElements());
        model.addAttribute("hasNext", clubsPage.hasNext());
        model.addAttribute("hasPrevious", clubsPage.hasPrevious());
        return "clubs-list";
    }

    @GetMapping("/clubs/{clubId}")
    public String clubDetail(@PathVariable("clubId") long clubId,
                             @RequestParam(defaultValue = "0") int eventPage,
                             Model model) {
        UserEntity user = new UserEntity();
        ClubDto clubDto = clubService.findClubById(clubId);

        // Získať eventy s pagináciou
        Page<EventDto> eventsPage = eventService.findEventsByClubId(clubId, eventPage, 2);

        String username = SecurityUtil.getSessionUser();
        if(username != null) {
            user = userService.findByUsername(username);
            model.addAttribute("user", user);
        }

        model.addAttribute("user", user);
        model.addAttribute("club", clubDto);
        model.addAttribute("events", eventsPage.getContent());
        model.addAttribute("currentEventPage", eventPage);
        model.addAttribute("totalEventPages", eventsPage.getTotalPages());
        model.addAttribute("totalEventItems", eventsPage.getTotalElements());
        model.addAttribute("hasNextEvent", eventsPage.hasNext());
        model.addAttribute("hasPreviousEvent", eventsPage.hasPrevious());

        return "clubs-detail";
    }

    @GetMapping("/clubs/new")
    public String createClubForm(Model model) {
        Club club = new Club();
        model.addAttribute("club", club);
        return "clubs-create";
    }

    @GetMapping("/clubs/{clubId}/delete")
    public String deleteClub(@PathVariable("clubId")Long clubId) {
        clubService.delete(clubId);
        return "redirect:/clubs";
    }

    @GetMapping("/clubs/search")
    public String searchClub(@RequestParam(value = "query") String query, Model model) {
        UserEntity user = new UserEntity();
        List<ClubDto> clubs = clubService.searchClubs(query);
        String username = SecurityUtil.getSessionUser();
        if(username != null) {
            user = userService.findByUsername(username);
            model.addAttribute("user", user);
        }
        model.addAttribute("user", user);
        model.addAttribute("clubs", clubs);
        return "clubs-list";
    }

    @PostMapping("/clubs/new")
    public String saveClub(@Valid @ModelAttribute("club") ClubDto clubDto, BindingResult result, Model model) {
        if(result.hasErrors()) {
            model.addAttribute("club", clubDto);
            return "clubs-create";
        }
        clubService.saveClub(clubDto);
        return "redirect:/clubs";
    }

    @GetMapping("/clubs/{clubId}/edit")
    public String editClubForm(@PathVariable("clubId") Long clubId, Model model) {
        ClubDto club = clubService.findClubById(clubId);
        model.addAttribute("club", club);
        return "clubs-edit";
    }
    @PostMapping("/clubs/{clubId}/edit")
    public String updateClub(@PathVariable("clubId") Long clubId,
                             @Valid @ModelAttribute("club") ClubDto club,
                             BindingResult result, Model model) {
        if(result.hasErrors()) {
            model.addAttribute("club", club);
            return "clubs-edit";
        }
        club.setId(clubId);
        clubService.updateClub(club);
        return "redirect:/clubs";
    }
    @GetMapping("/search")
    public String globalSearch(@RequestParam(value = "search") String query, Model model) {
        UserEntity user = new UserEntity();
        List<ClubDto> clubs = clubService.searchClubs(query);
        List<EventDto> events = eventService.searchEvents(query);

        String username = SecurityUtil.getSessionUser();
        if(username != null) {
            user = userService.findByUsername(username);
            model.addAttribute("user", user);
        }

        model.addAttribute("user", user);
        model.addAttribute("clubs", clubs);
        model.addAttribute("events", events);
        model.addAttribute("searchQuery", query);

        return "search-results";
    }

}
