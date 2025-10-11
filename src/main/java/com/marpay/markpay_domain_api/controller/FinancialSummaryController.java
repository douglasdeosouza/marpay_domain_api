package com.marpay.markpay_domain_api.controller;

import com.marpay.markpay_domain_api.dto.summary.FinancialSummaryDTO;
import com.marpay.markpay_domain_api.service.FinancialSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/summary")
@RequiredArgsConstructor
public class FinancialSummaryController {

    private final FinancialSummaryService financialSummaryService;


    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public FinancialSummaryDTO getSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return financialSummaryService.getFinancialSummary(startDate, endDate);
    }
}
