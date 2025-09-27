package com.marpay.markpay_domain_api.controller;

import com.marpay.markpay_domain_api.domain.creditcard.CreditCardForm;
import com.marpay.markpay_domain_api.domain.creditcard.CreditCardResponseDTO;
import com.marpay.markpay_domain_api.service.CreditCardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/credit-cards")
public class CreditCardController {

    private final CreditCardService creditCardService;

    public CreditCardController(CreditCardService creditCardService) {
        this.creditCardService = creditCardService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreditCardResponseDTO create(@RequestBody CreditCardForm form) {
        return creditCardService.save(form);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<CreditCardResponseDTO> list(Pageable pageable) {
        return creditCardService.findAll(pageable);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CreditCardResponseDTO getById(@PathVariable Long id) {
        return creditCardService.findById(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CreditCardResponseDTO update(@PathVariable Long id, @RequestBody CreditCardForm form) {
        return creditCardService.update(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        creditCardService.deleteById(id);
    }
}
