package com.qnu.helpdesk.service;

import com.qnu.helpdesk.dto.DeviceRequest;
import com.qnu.helpdesk.entity.Device;
import com.qnu.helpdesk.repository.DeviceRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public List<Device> findAll(String keyword) {

        String key = keyword == null
                ? ""
                : keyword.trim().toLowerCase(Locale.ROOT);

        return deviceRepository.findAll()
                .stream()
                .filter(device ->
                        contains(device.getDeviceCode(), key)
                        || contains(device.getDeviceName(), key)
                        || contains(device.getLocation(), key))
                .toList();
    }

    @Transactional
    public Device create(DeviceRequest request) {

        if (deviceRepository.existsByDeviceCode(
                request.deviceCode().trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Mã thiết bị đã tồn tại");
        }

        Device device = new Device();
        updateFields(device, request);

        return deviceRepository.save(device);
    }

    @Transactional
    public Device update(Long id, DeviceRequest request) {

        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy thiết bị"));

        String code = request.deviceCode().trim();

        deviceRepository.findByDeviceCode(code)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Mã thiết bị đã tồn tại");
                    }
                });

        updateFields(device, request);

        return deviceRepository.save(device);
    }

    private void updateFields(
            Device device,
            DeviceRequest request) {

        device.setDeviceCode(request.deviceCode().trim());
        device.setDeviceName(request.deviceName().trim());
        device.setCategory(request.category());
        device.setLocation(request.location());
        device.setStatus(request.status());
        device.setDescription(request.description());
    }

    private boolean contains(String value, String keyword) {
        return value != null
                && value.toLowerCase(Locale.ROOT).contains(keyword);
    }
}