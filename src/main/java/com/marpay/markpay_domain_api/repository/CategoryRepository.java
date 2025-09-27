package com.marpay.markpay_domain_api.repository;

import com.marpay.markpay_domain_api.domain.category.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
