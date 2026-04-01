package com.finance.service;

import com.finance.dto.RecordDTO;
import com.finance.entity.FinancialRecord;
import com.finance.entity.User;
import com.finance.exception.ResourceNotFoundException;
import com.finance.exception.UnauthorizedException;
import com.finance.repository.FinancialRecordRepository;
import com.finance.security.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FinancialRecordService {
    private final FinancialRecordRepository recordRepository;
    private final SecurityUtil securityUtil;

    public FinancialRecordService(FinancialRecordRepository recordRepository, SecurityUtil securityUtil) {
        this.recordRepository = recordRepository;
        this.securityUtil = securityUtil;
    }

    public RecordDTO createRecord(RecordDTO.CreateRecordRequest request) {
        // Check if user has permission (Viewer cannot create)
        String userRole = securityUtil.getCurrentUser().getRole().getName();
        if ("VIEWER".equals(userRole)) {
            throw new UnauthorizedException("Viewers cannot create records");
        }

        User currentUser = securityUtil.getCurrentUser();

        // Validate record type
        FinancialRecord.RecordType recordType;
        try {
            recordType = FinancialRecord.RecordType.valueOf(request.getType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid record type. Must be INCOME or EXPENSE");
        }

        FinancialRecord record = new FinancialRecord(
                request.getAmount(),
                recordType,
                request.getCategory(),
                request.getDate(),
                currentUser
        );
        record.setNotes(request.getNotes());

        FinancialRecord savedRecord = recordRepository.save(record);
        return mapToDTO(savedRecord);
    }

    public RecordDTO getRecordById(Long id) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + id));

        if (record.getDeleted()) {
            throw new ResourceNotFoundException("Record not found with id: " + id);
        }

        // Check authorization
        securityUtil.checkUserOwnership(record.getUser());

        return mapToDTO(record);
    }

    public List<RecordDTO> getUserRecords() {
        User currentUser = securityUtil.getCurrentUser();
        return recordRepository.findByUserAndDeletedFalseOrderByDateDesc(currentUser).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<RecordDTO> getRecordsByCategory(String category) {
        User currentUser = securityUtil.getCurrentUser();
        return recordRepository.findByUserAndCategoryAndDeletedFalseOrderByDateDesc(currentUser, category).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<RecordDTO> getRecordsByType(String type) {
        User currentUser = securityUtil.getCurrentUser();
        FinancialRecord.RecordType recordType;
        try {
            recordType = FinancialRecord.RecordType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid record type. Must be INCOME or EXPENSE");
        }
        return recordRepository.findByUserAndTypeAndDeletedFalseOrderByDateDesc(currentUser, recordType).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<RecordDTO> getRecordsByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        User currentUser = securityUtil.getCurrentUser();
        return recordRepository.findByUserAndDateBetweenAndDeletedFalseOrderByDateDesc(currentUser, startDate, endDate).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public RecordDTO updateRecord(Long id, RecordDTO.UpdateRecordRequest request) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + id));

        if (record.getDeleted()) {
            throw new ResourceNotFoundException("Record not found with id: " + id);
        }

        // Check authorization
        securityUtil.checkUserOwnership(record.getUser());

        // Check if user has permission (Viewer cannot update)
        String userRole = securityUtil.getCurrentUser().getRole().getName();
        if ("VIEWER".equals(userRole)) {
            throw new UnauthorizedException("Viewers cannot update records");
        }

        if (request.getAmount() != null) {
            record.setAmount(request.getAmount());
        }
        if (request.getCategory() != null && !request.getCategory().isEmpty()) {
            record.setCategory(request.getCategory());
        }
        if (request.getDate() != null) {
            record.setDate(request.getDate());
        }
        if (request.getNotes() != null) {
            record.setNotes(request.getNotes());
        }

        FinancialRecord updatedRecord = recordRepository.save(record);
        return mapToDTO(updatedRecord);
    }

    public void deleteRecord(Long id) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + id));

        if (record.getDeleted()) {
            throw new ResourceNotFoundException("Record not found with id: " + id);
        }

        // Check authorization
        securityUtil.checkUserOwnership(record.getUser());

        // Check if user has permission (Viewer cannot delete)
        String userRole = securityUtil.getCurrentUser().getRole().getName();
        if ("VIEWER".equals(userRole)) {
            throw new UnauthorizedException("Viewers cannot delete records");
        }

        // Soft delete
        record.setDeleted(true);
        recordRepository.save(record);
    }

    private RecordDTO mapToDTO(FinancialRecord record) {
        return RecordDTO.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType().name())
                .category(record.getCategory())
                .date(record.getDate())
                .notes(record.getNotes())
                .username(record.getUser().getUsername())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }
}
