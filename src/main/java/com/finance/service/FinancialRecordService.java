package com.finance.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.finance.dto.FinancialRecordDTO;
import com.finance.enums.Category;
import com.finance.enums.TransactionType;
import com.finance.model.FinancialRecord;
import com.finance.model.User;
import com.finance.repository.FinancialRecordRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;

    public Map<String, Object> createRecord(FinancialRecordDTO dto, User currentUser) {
        Map<String, Object> response = new HashMap<>();

        FinancialRecord record = new FinancialRecord();
        record.setAmount(dto.getAmount());
        record.setType(dto.getType());
        record.setCategory(dto.getCategory());
        record.setDate(dto.getDate());
        record.setNotes(dto.getNotes());
        record.setCreatedBy(currentUser);

        recordRepository.save(record);

        response.put("success", true);
        response.put("message", "Record created successfully");
        response.put("data", toMap(record));
        return response;
    }

    public Map<String, Object> getAllRecords(TransactionType type, Category category,
                                              LocalDate startDate, LocalDate endDate,
                                              int page, int size) {
        Page<FinancialRecord> records = recordRepository.findAllWithFilters(
                type, category, startDate, endDate, PageRequest.of(page, size)
        );

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", records.getContent().stream().map(this::toMap).toList());
        response.put("totalElements", records.getTotalElements());
        response.put("totalPages", records.getTotalPages());
        response.put("currentPage", page);
        return response;
    }

    public Map<String, Object> getRecordById(Long id) {
        Map<String, Object> response = new HashMap<>();

        FinancialRecord record = recordRepository.findByIdAndDeletedAtIsNull(id).orElse(null);
        if (record == null) {
            response.put("success", false);
            response.put("message", "Record not found");
            return response;
        }

        response.put("success", true);
        response.put("data", toMap(record));
        return response;
    }

    public Map<String, Object> updateRecord(Long id, FinancialRecordDTO dto) {
        Map<String, Object> response = new HashMap<>();

        FinancialRecord record = recordRepository.findByIdAndDeletedAtIsNull(id).orElse(null);
        if (record == null) {
            response.put("success", false);
            response.put("message", "Record not found");
            return response;
        }

        record.setAmount(dto.getAmount());
        record.setType(dto.getType());
        record.setCategory(dto.getCategory());
        record.setDate(dto.getDate());
        record.setNotes(dto.getNotes());

        recordRepository.save(record);

        response.put("success", true);
        response.put("message", "Record updated successfully");
        response.put("data", toMap(record));
        return response;
    }

    public Map<String, Object> deleteRecord(Long id) {
        Map<String, Object> response = new HashMap<>();

        FinancialRecord record = recordRepository.findByIdAndDeletedAtIsNull(id).orElse(null);
        if (record == null) {
            response.put("success", false);
            response.put("message", "Record not found");
            return response;
        }

        record.setDeletedAt(LocalDateTime.now());
        recordRepository.save(record);

        response.put("success", true);
        response.put("message", "Record deleted successfully");
        return response;
    }

    public Map<String, Object> toMap(FinancialRecord record) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", record.getId());
        map.put("amount", record.getAmount());
        map.put("type", record.getType());
        map.put("category", record.getCategory());
        map.put("date", record.getDate());
        map.put("notes", record.getNotes());
        map.put("createdBy", record.getCreatedBy().getName());
        map.put("createdAt", record.getCreatedAt());
        return map;
    }
}
