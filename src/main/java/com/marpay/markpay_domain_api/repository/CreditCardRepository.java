package com.marpay.markpay_domain_api.repository;

import com.marpay.markpay_domain_api.domain.creditcard.CreditCard;
import com.marpay.markpay_domain_api.domain.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface CreditCardRepository extends JpaRepository<CreditCard, Long> {
    long countByUser(User user);
    Page<CreditCard> findAllByUser(User user, Pageable pageable);

    @Query("SELECT SUM(cc.currentInvoiceValue) FROM CreditCard cc WHERE cc.user = :user")
    BigDecimal sumCurrentInvoiceValueByUser(User user);
}
