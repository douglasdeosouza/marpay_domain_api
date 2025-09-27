package com.marpay.markpay_domain_api.controller;

import com.marpay.markpay_domain_api.domain.transaction.TransactionForm;
import com.marpay.markpay_domain_api.domain.transaction.TransactionResponseDTO;
import com.marpay.markpay_domain_api.service.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponseDTO create(@RequestBody TransactionForm form) {
        return transactionService.save(form);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<TransactionResponseDTO> list(Pageable pageable) {
        return transactionService.findAll(pageable);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TransactionResponseDTO getById(@PathVariable Long id) {
        return transactionService.findById(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TransactionResponseDTO update(@PathVariable Long id, @RequestBody TransactionForm form) {
        return transactionService.update(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        transactionService.deleteById(id);
    }
}
