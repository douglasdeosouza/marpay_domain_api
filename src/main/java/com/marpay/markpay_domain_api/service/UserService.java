package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.user.User;
import com.marpay.markpay_domain_api.domain.user.UserForm;
import com.marpay.markpay_domain_api.domain.user.UserResponseDTO;
import com.marpay.markpay_domain_api.exception.EmailAlreadyExistsException;
import com.marpay.markpay_domain_api.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, @Lazy PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponseDTO save(UserForm form) {
        if (userRepository.findByEmail(form.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("Email '" + form.getEmail() + "' is already in use.");
        }

        User user = new User(form);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        User savedUser = userRepository.save(user);
        return new UserResponseDTO(savedUser);
    }

    public Page<UserResponseDTO> findAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponseDTO::new);
    }

    // This private method returns the entity for internal use (e.g., in update)
    private User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
    }

    // This public method returns the DTO for external use (e.g., in the controller)
    public UserResponseDTO findById(Long id) {
        User user = getUserById(id);
        return new UserResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO update(Long id, UserForm form) {
        User user = getUserById(id);

        if (form.getEmail() != null && !form.getEmail().isEmpty()) {
            userRepository.findByEmail(form.getEmail()).ifPresent(existingUser -> {
                if (!existingUser.getUserId().equals(id)) {
                    throw new EmailAlreadyExistsException("Email '" + form.getEmail() + "' is already in use by another account.");
                }
            });
            user.setEmail(form.getEmail());
        }

        if (form.getPassword() != null && !form.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        }
        User updatedUser = userRepository.save(user);
        return new UserResponseDTO(updatedUser);
    }

    @Transactional
    public void deleteById(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }
}
