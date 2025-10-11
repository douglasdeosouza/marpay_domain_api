package com.marpay.markpay_domain_api.repository;

import com.marpay.markpay_domain_api.domain.account.Account;
import com.marpay.markpay_domain_api.domain.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    long countByUser(User user);
    Page<Account> findAllByUser(User user, Pageable pageable);

    @Query("SELECT SUM(a.currentBalance) FROM Account a WHERE a.user = :user")
    BigDecimal sumCurrentBalanceByUser(User user);
}
