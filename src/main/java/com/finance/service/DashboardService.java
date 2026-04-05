package com.finance.service;

import com.finance.enums.TransactionType;
import com.finance.model.FinancialRecord;
import com.finance.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final FinancialRecordRepository recordRepository;
    private final FinancialRecordService recordService;

    public Map<String, Object> getSummary() {
        Map<String, Object> response = new HashMap<>();

        // Totals
        BigDecimal totalIncome = recordRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumByType(TransactionType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        // Category wise totals
        Map<String, BigDecimal> categoryTotals = new LinkedHashMap<>();
        recordRepository.sumByCategory().forEach(row -> {
            categoryTotals.put(row[0].toString(), (BigDecimal) row[1]);
        });

        // Recent 10 records
        List<FinancialRecord> recent = recordRepository.findRecent(PageRequest.of(0, 10));
        List<Map<String, Object>> recentList = recent.stream().map(recordService::toMap).toList();

        // Monthly trends (last 6 months)
        LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6).withDayOfMonth(1);
        List<Map<String, Object>> monthlyTrends = buildMonthlyTrends(
                recordRepository.monthlyTrends(sixMonthsAgo)
        );

        response.put("success", true);
        response.put("totalIncome", totalIncome);
        response.put("totalExpenses", totalExpenses);
        response.put("netBalance", netBalance);
        response.put("categoryWiseTotals", categoryTotals);
        response.put("recentActivity", recentList);
        response.put("monthlyTrends", monthlyTrends);

        return response;
    }

    private List<Map<String, Object>> buildMonthlyTrends(List<Object[]> rows) {
        // Group by year+month, merge INCOME and EXPENSE into one entry
        Map<String, Map<String, Object>> trendMap = new LinkedHashMap<>();

        for (Object[] row : rows) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            TransactionType type = TransactionType.valueOf(row[2].toString());
            BigDecimal amount = (BigDecimal) row[3];

            String key = year + "-" + String.format("%02d", month);

            trendMap.computeIfAbsent(key, k -> {
                Map<String, Object> entry = new HashMap<>();
                entry.put("month", key);
                entry.put("totalIncome", BigDecimal.ZERO);
                entry.put("totalExpenses", BigDecimal.ZERO);
                return entry;
            });

            if (type == TransactionType.INCOME) {
                trendMap.get(key).put("totalIncome", amount);
            } else {
                trendMap.get(key).put("totalExpenses", amount);
            }
        }

        return new ArrayList<>(trendMap.values());
    }
}
