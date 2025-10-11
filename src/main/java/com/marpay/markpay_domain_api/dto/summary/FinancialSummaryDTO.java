package com.marpay.markpay_domain_api.dto.summary;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinancialSummaryDTO {

    private BigDecimal totalAccountBalance;
    private BigDecimal totalCreditCardInvoice;
    private BigDecimal totalIncomeInPeriod;
    private BigDecimal totalExpenseInPeriod;

}
