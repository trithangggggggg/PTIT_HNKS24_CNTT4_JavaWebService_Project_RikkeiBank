package ra.project.rikkei_bank_project.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ra.project.rikkei_bank_project.model.dto.request.UserCreateRequest;
import ra.project.rikkei_bank_project.model.dto.request.UserUpdateRequest;
import ra.project.rikkei_bank_project.model.dto.response.UserResponse;

public interface UserService {
    Page<UserResponse> search(String keyword, Pageable pageable);

    UserResponse getById(Long id);

    UserResponse create(UserCreateRequest request);

    UserResponse update(Long id, UserUpdateRequest request);

    void delete(Long id);
}
