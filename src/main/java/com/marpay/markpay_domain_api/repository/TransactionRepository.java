package com.marpay.markpay_domain_api.repository;

import com.marpay.markpay_domain_api.domain.transaction.Transaction;
import com.marpay.markpay_domain_api.domain.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // This query is now much more efficient as it uses the direct, denormalized relationship.
    Page<Transaction> findAllByUser(User user, Pageable pageable);
}
