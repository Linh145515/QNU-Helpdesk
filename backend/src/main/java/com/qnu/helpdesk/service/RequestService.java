package com.qnu.helpdesk.service;

import com.qnu.helpdesk.dto.*;
import com.qnu.helpdesk.entity.Device;
import com.qnu.helpdesk.entity.Request;
import com.qnu.helpdesk.entity.RequestLog;
import com.qnu.helpdesk.entity.User;
import com.qnu.helpdesk.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RequestService {

    private final RequestRepository requestRepository;
    private final RequestLogRepository requestLogRepository;
    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;

    // FR-05: Gửi yêu cầu hỗ trợ
    @Transactional
    public RequestResponse create(
            CreateRequestDto dto,
            String username
    ) {

        User user = getCurrentUser(username);

        requireRole(user, "USER");

        Device device = deviceRepository
                .findById(dto.deviceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy thiết bị"
                ));

        Request request = new Request();

        request.setRequestCode(generateRequestCode());
        request.setUser(user);
        request.setDevice(device);
        request.setTitle(dto.title().trim());
        request.setDescription(dto.description().trim());
        request.setStatus("PENDING");

        Request saved = requestRepository.save(request);

        saveLog(
                saved,
                user,
                "PENDING",
                "Người dùng gửi yêu cầu hỗ trợ"
        );

        return RequestResponse.from(saved);
    }

    // FR-06, FR-07, FR-08: Danh sách yêu cầu theo vai trò
    @Transactional(readOnly = true)
    public List<RequestResponse> findAll(String username) {

        User user = getCurrentUser(username);

        List<Request> requests = switch (user.getRole()) {

            case "USER" ->
                    requestRepository.findByUser_Id(user.getId());

            case "TECHNICIAN" ->
                    requestRepository.findByTechnician_Id(user.getId());

            case "MANAGER" ->
                    requestRepository.findAll();

            default ->
                    throw new ResponseStatusException(
                            HttpStatus.FORBIDDEN,
                            "Không có quyền truy cập"
                    );
        };

        return requests.stream()
                .sorted(
                        Comparator.comparing(Request::getId)
                                .reversed()
                )
                .map(RequestResponse::from)
                .toList();
    }

    // Danh sách nhân viên kỹ thuật để phân công
    @Transactional(readOnly = true)
    public List<UserResponse> findTechnicians(String username) {

        User manager = getCurrentUser(username);

        requireRole(manager, "MANAGER");

        return userRepository.findByRole("TECHNICIAN")
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    // FR-07: Phân công xử lý yêu cầu
    @Transactional
    public RequestResponse assign(
            Long requestId,
            AssignRequestDto dto,
            String username
    ) {

        User manager = getCurrentUser(username);

        requireRole(manager, "MANAGER");

        Request request = findRequest(requestId);

        if (!"PENDING".equals(request.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chỉ được phân công yêu cầu đang chờ xử lý"
            );
        }

        User technician = userRepository
                .findById(dto.technicianId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy nhân viên kỹ thuật"
                ));

        if (!"TECHNICIAN".equals(technician.getRole())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tài khoản được chọn không phải nhân viên kỹ thuật"
            );
        }

        request.setTechnician(technician);
        request.setStatus("ASSIGNED");
        request.setUpdatedAt(LocalDateTime.now());

        Request saved = requestRepository.saveAndFlush(request);

        saveLog(
                saved,
                manager,
                "ASSIGNED",
                "Phân công cho: " + technician.getFullName()
        );

        return RequestResponse.from(saved);
    }

    // FR-08: Cập nhật tiến độ và kết quả xử lý
    @Transactional
    public RequestResponse updateStatus(
            Long requestId,
            UpdateRequestStatusDto dto,
            String username
    ) {

        User technician = getCurrentUser(username);

        requireRole(technician, "TECHNICIAN");

        Request request = findRequest(requestId);

        if (request.getTechnician() == null
                || !request.getTechnician().getId()
                        .equals(technician.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Yêu cầu không được phân công cho bạn"
            );
        }

        String currentStatus = request.getStatus();
        String newStatus = dto.status();

        boolean validTransition =
                ("ASSIGNED".equals(currentStatus)
                        && "IN_PROGRESS".equals(newStatus))

                || ("IN_PROGRESS".equals(currentStatus)
                        && "IN_PROGRESS".equals(newStatus))

                || ("IN_PROGRESS".equals(currentStatus)
                        && "COMPLETED".equals(newStatus));

        if (!validTransition) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chuyển trạng thái không hợp lệ"
            );
        }

        request.setStatus(newStatus);
        request.setUpdatedAt(LocalDateTime.now());

        Request saved = requestRepository.saveAndFlush(request);

        saveLog(
                saved,
                technician,
                newStatus,
                dto.note().trim()
        );

        return RequestResponse.from(saved);
    }

    // Xem lịch sử xử lý yêu cầu
    @Transactional(readOnly = true)
    public List<RequestLogResponse> findLogs(
            Long requestId,
            String username
    ) {

        User user = getCurrentUser(username);

        Request request = findRequest(requestId);

        boolean allowed = switch (user.getRole()) {

            case "MANAGER" -> true;

            case "USER" ->
                    request.getUser().getId().equals(user.getId());

            case "TECHNICIAN" ->
                    request.getTechnician() != null
                    && request.getTechnician().getId()
                            .equals(user.getId());

            default -> false;
        };

        if (!allowed) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Không có quyền xem lịch sử yêu cầu"
            );
        }

        return requestLogRepository
                .findByRequest_IdOrderByCreatedAtAsc(requestId)
                .stream()
                .map(RequestLogResponse::from)
                .toList();
    }

    // Lấy tài khoản đang đăng nhập
    private User getCurrentUser(String username) {

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Tài khoản không tồn tại"
                ));
    }

    // Tìm yêu cầu theo ID
    private Request findRequest(Long id) {

        return requestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy yêu cầu"
                ));
    }

    // Kiểm tra vai trò
    private void requireRole(User user, String role) {

        if (!role.equals(user.getRole())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Không có quyền thực hiện chức năng này"
            );
        }
    }

    // Lưu lịch sử xử lý
    private void saveLog(
            Request request,
            User updatedBy,
            String status,
            String note
    ) {

        RequestLog log = new RequestLog();

        log.setRequest(request);
        log.setUpdatedBy(updatedBy);
        log.setStatus(status);
        log.setNote(note);

        requestLogRepository.save(log);
    }

    // Sinh mã yêu cầu
    private String generateRequestCode() {

        String code;

        do {

            code = "REQ-" + UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 16)
                    .toUpperCase(java.util.Locale.ROOT);

        } while (
                requestRepository.findByRequestCode(code).isPresent()
        );

        return code;
    }
}