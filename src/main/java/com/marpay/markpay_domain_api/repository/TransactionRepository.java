package com.marpay.markpay_domain_api.repository;

import com.marpay.markpay_domain_api.domain.transaction.Transaction;
import com.marpay.markpay_domain_api.domain.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t WHERE t.account.user = :user OR t.creditCard.user = :user")
    Page<Transaction> findAllByUser(User user, Pageable pageable);
}
