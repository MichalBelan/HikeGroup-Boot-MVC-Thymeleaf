package uim.fei.stuba.sk.web.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import uim.fei.stuba.sk.web.model.Role;
import uim.fei.stuba.sk.web.model.UserEntity;
import uim.fei.stuba.sk.web.repository.RoleRepository;
import uim.fei.stuba.sk.web.repository.UserRepository;

import java.util.Arrays;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Create roles if they don't exist
        if (roleRepository.count() == 0) {
            Role userRole = new Role();
            userRole.setName("ROLE_USER");
            roleRepository.save(userRole);

            Role adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            roleRepository.save(adminRole);
        }

        // Create admin user if doesn't exist
        if (userRepository.findByUsername("admin") == null) {
            Role adminRole = roleRepository.findByName("ROLE_ADMIN");
            if (adminRole != null) {
                UserEntity admin = new UserEntity();
                admin.setUsername("admin");
                admin.setEmail("admin@example.com");
                admin.setPassword(passwordEncoder.encode("admin"));
                admin.setRoles(Arrays.asList(adminRole));
                userRepository.save(admin);
            }
        }
    }

}