package org.example.springmanager2.Service;

import org.example.springmanager2.Entity.ForgotPasswordToken;
import org.example.springmanager2.Entity.Personne;
import org.example.springmanager2.Repository.ForgotPasswordTokenRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PasswordResetService {

    private static final long EXPIRATION_MINUTES = 15;

    private final ForgotPasswordTokenRepository tokenRepository;
    private final RolesRouter rolesRouter;

    public PasswordResetService(
            ForgotPasswordTokenRepository tokenRepository,
            RolesRouter rolesRouter
    ) {
        this.tokenRepository = tokenRepository;
        this.rolesRouter = rolesRouter;
    }

    // 🔐 CREATE TOKEN
    public String createToken(String email) {

        String token = UUID.randomUUID().toString();

        ForgotPasswordToken resetToken =
                new ForgotPasswordToken(token, email);

        tokenRepository.save(resetToken);

        return token;
    }

    // 📧 SEND EMAIL (TEMPORAIRE)
    public void sendResetEmail(String email, String token) {
        System.out.println(
                "Reset link: http://localhost:8080/reset-password?token=" + token
        );
    }

    // 👤 GET USER FROM TOKEN
    public Personne getUserFromToken(String token) {

        ForgotPasswordToken resetToken =
                tokenRepository.findByToken(token).orElse(null);

        if (resetToken == null) return null;

        return (Personne) rolesRouter.loadByEmail(resetToken.getEmail());
    }

    // ⏰ CHECK EXPIRATION
    public boolean isTokenExpired(String token) {

        ForgotPasswordToken resetToken =
                tokenRepository.findByToken(token).orElse(null);

        if (resetToken == null) return true;

        return resetToken.getCreatedAt()
                .plusMinutes(EXPIRATION_MINUTES)
                .isBefore(LocalDateTime.now());
    }

    public void invalidateToken(String token) {
        ForgotPasswordToken t = tokenRepository.findByToken(token).orElse(null);
        if (t != null) {
            tokenRepository.delete(t);
        }
    }

}
