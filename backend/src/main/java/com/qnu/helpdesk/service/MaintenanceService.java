package com.qnu.helpdesk.service;

import com.qnu.helpdesk.dto.*;
import com.qnu.helpdesk.entity.Device;
import com.qnu.helpdesk.entity.Maintenance;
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

@Service
@Transactional
@RequiredArgsConstructor
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;

    // Danh sách bảo trì theo vai trò
    @Transactional(readOnly = true)
    public List<MaintenanceResponse> getAll(String username) {

        User user = getCurrentUser(username);

        List<Maintenance> items = switch (user.getRole()) {
            case "MANAGER" ->
                    maintenanceRepository.findAll();

            case "TECHNICIAN" ->
                    maintenanceRepository
                            .findByTechnician_Id(user.getId());

            default -> throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Không có quyền xem kế hoạch bảo trì"
            );
        };

        return items.stream()
                .sorted(Comparator.comparing(
                        Maintenance::getId).reversed())
                .map(this::toResponse)
                .toList();
    }

    // FR-09: Lập kế hoạch bảo trì
    public MaintenanceResponse create(
            MaintenanceRequest request,
            String username
    ) {
        requireRole(getCurrentUser(username), "MANAGER");

        Maintenance maintenance = new Maintenance();

        applyRequest(maintenance, request);
        maintenance.setStatus("PLANNED");

        return toResponse(
                maintenanceRepository.saveAndFlush(maintenance)
        );
    }

    // FR-09: Cập nhật kế hoạch bảo trì
    public MaintenanceResponse update(
            Long id,
            MaintenanceRequest request,
            String username
    ) {
        requireRole(getCurrentUser(username), "MANAGER");

        Maintenance maintenance = findMaintenance(id);

        if (!"PLANNED".equals(maintenance.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chỉ được chỉnh sửa kế hoạch chưa phân công"
            );
        }

        applyRequest(maintenance, request);

        return toResponse(
                maintenanceRepository.saveAndFlush(maintenance)
        );
    }

    // FR-09: Phân công kỹ thuật viên
    public MaintenanceResponse assign(
            Long id,
            AssignMaintenanceDto dto,
            String username
    ) {
        requireRole(getCurrentUser(username), "MANAGER");

        Maintenance maintenance = findMaintenance(id);

        if (!"PLANNED".equals(maintenance.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chỉ được phân công kế hoạch chưa phân công"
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
                    "Tài khoản được chọn không phải kỹ thuật viên"
            );
        }

        maintenance.setTechnician(technician);
        maintenance.setStatus("ASSIGNED");

        return toResponse(
                maintenanceRepository.saveAndFlush(maintenance)
        );
    }

    // FR-11: Tiếp nhận và hoàn thành bảo trì
    public MaintenanceResponse updateStatus(
            Long id,
            UpdateMaintenanceStatusDto dto,
            String username
    ) {
        User technician = getCurrentUser(username);

        requireRole(technician, "TECHNICIAN");

        Maintenance maintenance = findMaintenance(id);

        if (maintenance.getTechnician() == null
                || !maintenance.getTechnician().getId()
                        .equals(technician.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Công việc không được phân công cho bạn"
            );
        }

        String currentStatus = maintenance.getStatus();
        String newStatus = dto.status();

        boolean validTransition =
                ("ASSIGNED".equals(currentStatus)
                        && "IN_PROGRESS".equals(newStatus))
                ||
                ("IN_PROGRESS".equals(currentStatus)
                        && "COMPLETED".equals(newStatus));

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chuyển trạng thái bảo trì không hợp lệ"
            );
        }

        if ("COMPLETED".equals(newStatus)) {

            if (dto.resultNote() == null
                    || dto.resultNote().isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Vui lòng nhập kết quả bảo trì"
                );
            }

            maintenance.setResultNote(
                    dto.resultNote().trim()
            );

            maintenance.setCompletedAt(
                    LocalDateTime.now()
            );
        }

        maintenance.setStatus(newStatus);

        return toResponse(
                maintenanceRepository.saveAndFlush(maintenance)
        );
    }

    // Kiểm tra và cập nhật thông tin kế hoạch
    private void applyRequest(
            Maintenance maintenance,
            MaintenanceRequest request
    ) {
        if (request.deviceId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vui lòng chọn thiết bị"
            );
        }

        if (request.title() == null
                || request.title().isBlank()
                || request.title().trim().length() > 200) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tiêu đề phải có từ 1 đến 200 ký tự"
            );
        }

        if (request.maintenanceDate() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vui lòng chọn ngày bảo trì"
            );
        }

        if (request.description() != null
                && request.description().length() > 5000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nội dung bảo trì tối đa 5000 ký tự"
            );
        }

        Device device = deviceRepository
                .findById(request.deviceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy thiết bị"
                ));

        maintenance.setDevice(device);
        maintenance.setTitle(request.title().trim());
        maintenance.setMaintenanceDate(
                request.maintenanceDate()
        );
        maintenance.setDescription(
                request.description() == null
                        ? null
                        : request.description().trim()
        );
    }

    private Maintenance findMaintenance(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy kế hoạch bảo trì"
                ));
    }

    private User getCurrentUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Tài khoản không tồn tại"
                ));
    }

    private void requireRole(User user, String role) {
        if (!role.equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Không có quyền thực hiện chức năng này"
            );
        }
    }

    private MaintenanceResponse toResponse(
            Maintenance maintenance
    ) {
        Device device = maintenance.getDevice();
        User technician = maintenance.getTechnician();

        return new MaintenanceResponse(
                maintenance.getId(),
                device.getId(),
                device.getDeviceCode(),
                device.getDeviceName(),
                maintenance.getTitle(),
                maintenance.getMaintenanceDate(),
                maintenance.getStatus(),
                maintenance.getDescription(),
                maintenance.getCreatedAt(),
                technician == null
                        ? null : technician.getId(),
                technician == null
                        ? null : technician.getFullName(),
                maintenance.getResultNote(),
                maintenance.getCompletedAt()
        );
    }
}