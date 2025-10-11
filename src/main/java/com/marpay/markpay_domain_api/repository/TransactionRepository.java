package com.marpay.markpay_domain_api.repository;

import com.marpay.markpay_domain_api.domain.transaction.Transaction;
import com.marpay.markpay_domain_api.domain.transaction.TransactionType;
import com.marpay.markpay_domain_api.domain.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // This query is now much more efficient as it uses the direct, denormalized relationship.
    Page<Transaction> findAllByUser(User user, Pageable pageable);

    @Query("SELECT SUM(t.value) FROM Transaction t WHERE t.user = :user AND t.type = :type AND t.date BETWEEN :startDate AND :endDate")
    BigDecimal sumValueByUserAndTypeAndDateBetween(
            @Param("user") User user,
            @Param("type") TransactionType type,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
