package com.marpay.markpay_domain_api.controller;

import com.marpay.markpay_domain_api.domain.account.AccountForm;
import com.marpay.markpay_domain_api.domain.account.AccountResponseDTO;
import com.marpay.markpay_domain_api.service.AccountService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponseDTO create(@RequestBody AccountForm form) {
        return accountService.save(form);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<AccountResponseDTO> list(Pageable pageable) {
        return accountService.findAll(pageable);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AccountResponseDTO getById(@PathVariable Long id) {
        return accountService.findById(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AccountResponseDTO update(@PathVariable Long id, @RequestBody AccountForm form) {
        return accountService.update(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        accountService.deleteById(id);
    }
}
