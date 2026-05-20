package com.bloodbank.controller.api;

import com.bloodbank.dto.BloodRequestDTO;
import com.bloodbank.entity.BloodRequest;
import com.bloodbank.service.BloodRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blood-requests")
@RequiredArgsConstructor
@Tag(name = "Blood Requests API", description = "Blood request management endpoints")
public class BloodRequestApiController {

    private final BloodRequestService bloodRequestService;

    @GetMapping
    @Operation(summary = "Get all blood requests")
    public ResponseEntity<Page<BloodRequestDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(bloodRequestService.findAll(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get blood request by ID")
    public ResponseEntity<BloodRequestDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(bloodRequestService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Create blood request")
    public ResponseEntity<BloodRequestDTO> create(@Valid @RequestBody BloodRequestDTO dto) {
        return ResponseEntity.ok(bloodRequestService.save(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update blood request")
    public ResponseEntity<BloodRequestDTO> update(@PathVariable Long id, @RequestBody BloodRequestDTO dto) {
        return ResponseEntity.ok(bloodRequestService.update(id, dto));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve blood request and deduct stock")
    public ResponseEntity<BloodRequestDTO> approve(@PathVariable Long id) {
        return ResponseEntity.ok(bloodRequestService.approve(id));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject blood request")
    public ResponseEntity<BloodRequestDTO> reject(@PathVariable Long id) {
        return ResponseEntity.ok(bloodRequestService.reject(id));
    }

    @GetMapping("/pending")
    @Operation(summary = "Get pending requests sorted by AI priority")
    public ResponseEntity<List<BloodRequestDTO>> getPending() {
        return ResponseEntity.ok(bloodRequestService.getPendingPrioritized());
    }

    @GetMapping("/stats")
    @Operation(summary = "Get request stats by status")
    public ResponseEntity<Map<String, Long>> getStats() {
        return ResponseEntity.ok(Map.of(
                "pending", bloodRequestService.countByStatus(BloodRequest.Status.PENDING),
                "approved", bloodRequestService.countByStatus(BloodRequest.Status.APPROVED),
                "rejected", bloodRequestService.countByStatus(BloodRequest.Status.REJECTED)
        ));
    }
}
