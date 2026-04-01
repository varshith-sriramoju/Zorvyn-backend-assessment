package com.finance.controller;

import com.finance.dto.RecordDTO;
import com.finance.service.FinancialRecordService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/records")
@CrossOrigin(origins = "*", maxAge = 3600)
public class FinancialRecordController {
    private final FinancialRecordService recordService;

    public FinancialRecordController(FinancialRecordService recordService) {
        this.recordService = recordService;
    }

    @PostMapping
    public ResponseEntity<RecordDTO> createRecord(@Valid @RequestBody RecordDTO.CreateRecordRequest request) {
        RecordDTO record = recordService.createRecord(request);
        return new ResponseEntity<>(record, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecordDTO> getRecordById(@PathVariable Long id) {
        RecordDTO record = recordService.getRecordById(id);
        return new ResponseEntity<>(record, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<RecordDTO>> getUserRecords() {
        List<RecordDTO> records = recordService.getUserRecords();
        return new ResponseEntity<>(records, HttpStatus.OK);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<RecordDTO>> getRecordsByCategory(@PathVariable String category) {
        List<RecordDTO> records = recordService.getRecordsByCategory(category);
        return new ResponseEntity<>(records, HttpStatus.OK);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<RecordDTO>> getRecordsByType(@PathVariable String type) {
        List<RecordDTO> records = recordService.getRecordsByType(type);
        return new ResponseEntity<>(records, HttpStatus.OK);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<RecordDTO>> getRecordsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<RecordDTO> records = recordService.getRecordsByDateRange(startDate, endDate);
        return new ResponseEntity<>(records, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecordDTO> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody RecordDTO.UpdateRecordRequest request) {
        RecordDTO record = recordService.updateRecord(id, request);
        return new ResponseEntity<>(record, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        recordService.deleteRecord(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
