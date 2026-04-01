package com.finance.service;

import com.finance.dto.DashboardDTO;
import com.finance.entity.User;
import com.finance.exception.UnauthorizedException;
import com.finance.repository.FinancialRecordRepository;
import com.finance.security.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final FinancialRecordRepository recordRepository;
    private final SecurityUtil securityUtil;

    public DashboardService(FinancialRecordRepository recordRepository, SecurityUtil securityUtil) {
        this.recordRepository = recordRepository;
        this.securityUtil = securityUtil;
    }

    public DashboardDTO getDashboardSummary() {
        // Check if user has permission (only Analyst and Admin can access)
        String userRole = securityUtil.getCurrentUser().getRole().getName();
        if ("VIEWER".equals(userRole)) {
            throw new UnauthorizedException("Viewers cannot access dashboard analytics");
        }

        User currentUser = securityUtil.getCurrentUser();

        BigDecimal totalIncome = recordRepository.findTotalIncomeByUser(currentUser);
        BigDecimal totalExpense = recordRepository.findTotalExpenseByUser(currentUser);
        if (totalIncome == null) totalIncome = BigDecimal.ZERO;
        if (totalExpense == null) totalExpense = BigDecimal.ZERO;

        BigDecimal netBalance = totalIncome.subtract(totalExpense);
        Long totalTransactions = recordRepository.countByUserAndNotDeleted(currentUser);
        Integer activeRecordsCount = totalTransactions != null ? totalTransactions.intValue() : 0;

        return DashboardDTO.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netBalance(netBalance)
                .totalTransactions(totalTransactions)
                .activeRecordsCount(activeRecordsCount)
                .build();
    }

    public Map<String, BigDecimal> getCategoryWiseTotals() {
        // Check if user has permission
        String userRole = securityUtil.getCurrentUser().getRole().getName();
        if ("VIEWER".equals(userRole)) {
            throw new UnauthorizedException("Viewers cannot access analytics data");
        }

        User currentUser = securityUtil.getCurrentUser();
        Map<String, BigDecimal> categoryTotals = new HashMap<>();

        // In a real scenario, you would query the database for category aggregation
        // For this implementation, we'll return an empty map
        // This can be enhanced with a custom query or post-processing

        return categoryTotals;
    }

    public DashboardDTO.MonthlySummary getMonthlySummary(String month) {
        // Check if user has permission
        String userRole = securityUtil.getCurrentUser().getRole().getName();
        if ("VIEWER".equals(userRole)) {
            throw new UnauthorizedException("Viewers cannot access analytics data");
        }

        // This would require more complex querying based on date ranges
        // For this implementation, returning a basic structure
        return DashboardDTO.MonthlySummary.builder()
                .month(month)
                .income(BigDecimal.ZERO)
                .expense(BigDecimal.ZERO)
                .netBalance(BigDecimal.ZERO)
                .build();
    }
}
