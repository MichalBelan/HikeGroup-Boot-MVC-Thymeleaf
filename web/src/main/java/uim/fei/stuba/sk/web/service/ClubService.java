package uim.fei.stuba.sk.web.service;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import uim.fei.stuba.sk.web.dto.ClubDto;
import uim.fei.stuba.sk.web.model.Club;

import java.util.List;

public interface ClubService {
    List<ClubDto> findAllClubs();
    Club saveClub(ClubDto clubDto);
    ClubDto findClubById(long clubId);
    void updateClub(ClubDto club);
    void delete(Long clubId);
    List<ClubDto> searchClubs(String query);
    Page<ClubDto> findAllClubs(int page, int size);


    void deleteClub(Long id);

}
