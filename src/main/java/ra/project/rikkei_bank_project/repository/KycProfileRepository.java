package ra.project.rikkei_bank_project.repository;

import ra.project.rikkei_bank_project.model.entity.KycProfile;
import ra.project.rikkei_bank_project.model.entity.User;
import ra.project.rikkei_bank_project.model.entity.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KycProfileRepository extends JpaRepository<KycProfile, Long> {
    Optional<KycProfile> findByUser(User user);

    Page<KycProfile> findByStatus(Status status, Pageable pageable);
}
