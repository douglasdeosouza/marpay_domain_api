package com.marpay.markpay_domain_api.controller;

import com.marpay.markpay_domain_api.domain.user.UserForm;
import com.marpay.markpay_domain_api.domain.user.UserResponseDTO;
import com.marpay.markpay_domain_api.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO create(@RequestBody UserForm userForm){
        return userService.save(userForm);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<UserResponseDTO> list(Pageable pageable){
        return userService.findAll(pageable);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserResponseDTO getById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserResponseDTO update(@PathVariable Long id, @RequestBody UserForm form) {
        return userService.update(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.deleteById(id);
    }
}
