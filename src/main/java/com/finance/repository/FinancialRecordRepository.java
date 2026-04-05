package com.finance.repository;

import com.finance.enums.Category;
import com.finance.enums.TransactionType;
import com.finance.model.FinancialRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    Optional<FinancialRecord> findByIdAndDeletedAtIsNull(Long id);

    // Filter with pagination
    @Query("""
        SELECT r FROM FinancialRecord r
        WHERE r.deletedAt IS NULL
          AND (:type IS NULL OR r.type = :type)
          AND (:category IS NULL OR r.category = :category)
          AND (:startDate IS NULL OR r.date >= :startDate)
          AND (:endDate IS NULL OR r.date <= :endDate)
        ORDER BY r.date DESC
    """)
    Page<FinancialRecord> findAllWithFilters(
            @Param("type") TransactionType type,
            @Param("category") Category category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );

    // Total income or expense
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = :type AND r.deletedAt IS NULL")
    BigDecimal sumByType(@Param("type") TransactionType type);

    // Category wise totals
    @Query("SELECT r.category, SUM(r.amount) FROM FinancialRecord r WHERE r.deletedAt IS NULL GROUP BY r.category")
    List<Object[]> sumByCategory();

    // Monthly trends
    @Query("""
        SELECT YEAR(r.date), MONTH(r.date), r.type, SUM(r.amount)
        FROM FinancialRecord r
        WHERE r.deletedAt IS NULL AND r.date >= :startDate
        GROUP BY YEAR(r.date), MONTH(r.date), r.type
        ORDER BY YEAR(r.date), MONTH(r.date)
    """)
    List<Object[]> monthlyTrends(@Param("startDate") LocalDate startDate);

    // Recent records
    @Query("SELECT r FROM FinancialRecord r WHERE r.deletedAt IS NULL ORDER BY r.createdAt DESC")
    List<FinancialRecord> findRecent(Pageable pageable);
}
