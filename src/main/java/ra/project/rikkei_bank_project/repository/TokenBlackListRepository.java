package ra.project.rikkei_bank_project.repository;

import ra.project.rikkei_bank_project.model.entity.TokenBlackList;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenBlackListRepository extends JpaRepository<TokenBlackList, Long> {
    boolean existsByAccessToken(String accessToken);
}
