package ra.project.rikkei_bank_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ra.project.rikkei_bank_project.model.dto.request.UserCreateRequest;
import ra.project.rikkei_bank_project.model.dto.request.UserUpdateRequest;
import ra.project.rikkei_bank_project.model.dto.response.ApiDataResponse;
import ra.project.rikkei_bank_project.model.dto.response.UserResponse;
import ra.project.rikkei_bank_project.service.UserService;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiDataResponse<Page<UserResponse>>> search(
            @RequestParam(required = false) String keyword,
            Pageable pageable) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Lấy danh sách người dùng thành công",
                userService.search(keyword, pageable),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiDataResponse<UserResponse>> getById(@PathVariable Long id) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Lấy thông tin người dùng thành công",
                userService.getById(id),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ApiDataResponse<UserResponse>> create(
            @Valid @RequestBody UserCreateRequest request) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Tạo người dùng thành công",
                userService.create(request),
                null,
                HttpStatus.CREATED
        ), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiDataResponse<UserResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Cập nhật người dùng thành công",
                userService.update(id, request),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiDataResponse<?>> delete(@PathVariable Long id) {
        userService.delete(id);
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Xóa người dùng thành công",
                null,
                null,
                HttpStatus.NO_CONTENT
        ), HttpStatus.NO_CONTENT);
    }
}
