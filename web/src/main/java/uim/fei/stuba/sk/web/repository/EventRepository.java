package uim.fei.stuba.sk.web.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uim.fei.stuba.sk.web.model.Event;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    @Query("SELECT e FROM Event e WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Event> searchEvents(String query);
    Page<Event> findByClubId(Long clubId, Pageable pageable);
    List<Event> findByClubId(Long clubId);
}
