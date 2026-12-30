package com.qnu.helpdesk.service;

import com.qnu.helpdesk.dto.UserRequest;
import com.qnu.helpdesk.dto.UserResponse;
import com.qnu.helpdesk.entity.User;
import com.qnu.helpdesk.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserResponse> findAll(String keyword) {

        String key = keyword == null
                ? ""
                : keyword.trim().toLowerCase(Locale.ROOT);

        return userRepository.findAll()
                .stream()
                .filter(user ->
                        contains(user.getUsername(), key)
                        || contains(user.getFullName(), key)
                        || contains(user.getDepartment(), key)
                        || contains(user.getEmail(), key))
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse create(UserRequest request) {

        String username = request.username().trim();

        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tên đăng nhập đã tồn tại");
        }

        if (request.password() == null
                || request.password().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vui lòng nhập mật khẩu");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(encodePassword(request.password()));

        updateFields(user, request);

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse update(
            Long id,
            UserRequest request,
            String currentUsername) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy người dùng"));

        if (!user.getUsername().equals(request.username().trim())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Không được thay đổi tên đăng nhập");
        }

        if (user.getUsername().equals(currentUsername)
                && !user.getRole().equals(request.role())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Không thể tự thay đổi vai trò của mình");
        }

        if (request.password() != null
                && !request.password().isBlank()) {
            user.setPassword(encodePassword(request.password()));
        }

        updateFields(user, request);

        return UserResponse.from(userRepository.save(user));
    }

    private void updateFields(User user, UserRequest request) {
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setDepartment(request.department());
        user.setRole(request.role());
    }

    private String encodePassword(String password) {
        if (password.getBytes(
                java.nio.charset.StandardCharsets.UTF_8
        ).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Mật khẩu vượt quá giới hạn BCrypt");
        }

        return passwordEncoder.encode(password);
    }

    private boolean contains(String value, String keyword) {
        return value != null
                && value.toLowerCase(Locale.ROOT).contains(keyword);
    }
}