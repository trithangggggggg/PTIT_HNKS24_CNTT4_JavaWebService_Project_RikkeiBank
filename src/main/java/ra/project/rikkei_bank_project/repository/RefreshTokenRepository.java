package ra.project.rikkei_bank_project.repository;

import ra.project.rikkei_bank_project.model.entity.RefreshToken;
import ra.project.rikkei_bank_project.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);

    void deleteByUser(User user);
}
