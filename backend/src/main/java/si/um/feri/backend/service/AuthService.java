
package si.um.feri.backend.service;

import si.um.feri.backend.model.AppUser;
import si.um.feri.backend.model.AuthToken;
import si.um.feri.backend.repository.AppUserRepository;
import si.um.feri.backend.repository.AuthTokenRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final AuthTokenRepository authTokenRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(
            AppUserRepository appUserRepository,
            AuthTokenRepository authTokenRepository) {

        this.appUserRepository = appUserRepository;
        this.authTokenRepository = authTokenRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public AppUser register(String username, String password) {

        if (appUserRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }

        String passwordHash = passwordEncoder.encode(password);

        AppUser user = new AppUser(username, passwordHash);
        user.setRole(AppUser.Role.USER);

        return appUserRepository.save(user);
    }

    public AuthToken login(String username, String password) {

        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("Invalid username or password"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("Invalid username or password");
        }

        String tokenValue = UUID.randomUUID().toString();

        AuthToken token = new AuthToken(tokenValue, user);

        return authTokenRepository.save(token);
    }

    public void logout(String tokenValue) {

        AuthToken token = authTokenRepository.findByToken(tokenValue)
                .orElseThrow(() ->
                        new RuntimeException("Invalid token"));

        if (!token.isValid()) {
            throw new RuntimeException("Token is already invalid");
        }

        token.setValid(false);

        authTokenRepository.save(token);
    }

    public AppUser getUserFromValidToken(String tokenValue) {

        AuthToken token = authTokenRepository.findByToken(tokenValue)
                .orElseThrow(() ->
                        new RuntimeException("Invalid token"));

        if (!token.isValid()) {
            throw new RuntimeException("Token is invalid");
        }

        return token.getUser();
    }
}
