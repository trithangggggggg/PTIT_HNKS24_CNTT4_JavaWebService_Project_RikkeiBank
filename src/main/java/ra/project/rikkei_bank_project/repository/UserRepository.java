package ra.project.rikkei_bank_project.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ra.project.rikkei_bank_project.model.dto.response.UserResponse;
import ra.project.rikkei_bank_project.model.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    @Query("""
        select new ra.project.rikkei_bank_project.model.dto.response.UserResponse(
            u.id, u.username, u.phoneNumber, u.email, u.isActive, u.isKyc, r.name, u.createdAt
        )
        from AppUser u
        left join u.role r
        where u.isActive = true
        and (:keyword is null
            or lower(u.username) like lower(concat('%', :keyword, '%'))
            or lower(u.email) like lower(concat('%', :keyword, '%'))
            or u.phoneNumber like concat('%', :keyword, '%'))
        """)
    Page<UserResponse> searchUsers(String keyword, Pageable pageable);
}


