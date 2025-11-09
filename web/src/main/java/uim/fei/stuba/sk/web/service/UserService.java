package uim.fei.stuba.sk.web.service;

import jakarta.validation.constraints.NotEmpty;
import uim.fei.stuba.sk.web.dto.RegistrationDto;
import uim.fei.stuba.sk.web.model.UserEntity;

public interface UserService {
    void saveUser(RegistrationDto registrationDto);
    UserEntity findByUsername(String username);
    UserEntity findByEmail(String email);
}
