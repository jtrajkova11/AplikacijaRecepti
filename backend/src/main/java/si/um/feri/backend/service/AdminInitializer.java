
package si.um.feri.backend.service;

import si.um.feri.backend.model.AppUser;
import si.um.feri.backend.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${ADMIN_USERNAME:}")
    private String adminUsername;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    public AdminInitializer(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public void run(String... args) {

        if (adminUsername == null || adminUsername.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {
            System.out.println("Admin account was not configured.");
            return;
        }

        AppUser admin = appUserRepository.findByUsername(adminUsername)
                .orElse(null);

        if (admin == null) {
            admin = new AppUser(
                    adminUsername,
                    passwordEncoder.encode(adminPassword)
            );
        }

        admin.setRole(AppUser.Role.ADMIN);
        appUserRepository.save(admin);

        System.out.println("Administrator account is configured.");
    }
}
