package com.finance.repository;

import com.finance.entity.FinancialRecord;
import com.finance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {
    List<FinancialRecord> findByUserAndDeletedFalseOrderByDateDesc(User user);

    List<FinancialRecord> findByUserAndCategoryAndDeletedFalseOrderByDateDesc(User user, String category);

    List<FinancialRecord> findByUserAndTypeAndDeletedFalseOrderByDateDesc(User user, FinancialRecord.RecordType type);

    List<FinancialRecord> findByUserAndDateBetweenAndDeletedFalseOrderByDateDesc(User user, LocalDate startDate, LocalDate endDate);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM FinancialRecord f WHERE f.user = :user AND f.type = 'INCOME' AND f.deleted = false")
    BigDecimal findTotalIncomeByUser(@Param("user") User user);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM FinancialRecord f WHERE f.user = :user AND f.type = 'EXPENSE' AND f.deleted = false")
    BigDecimal findTotalExpenseByUser(@Param("user") User user);

    @Query("SELECT COUNT(f) FROM FinancialRecord f WHERE f.user = :user AND f.deleted = false")
    Long countByUserAndNotDeleted(@Param("user") User user);

    @Query("SELECT f FROM FinancialRecord f WHERE f.user = :user AND f.deleted = false ORDER BY f.date DESC LIMIT 10")
    List<FinancialRecord> findRecentActivityByUser(@Param("user") User user);
}
