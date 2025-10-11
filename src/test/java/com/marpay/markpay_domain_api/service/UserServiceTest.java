package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.user.User;
import com.marpay.markpay_domain_api.domain.user.UserForm;
import com.marpay.markpay_domain_api.domain.user.UserResponseDTO;
import com.marpay.markpay_domain_api.exception.EmailAlreadyExistsException;
import com.marpay.markpay_domain_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private UserForm userForm;

    @BeforeEach
    void setUp() {
        userForm = new UserForm();
        userForm.setEmail("test@example.com");
        userForm.setPassword("plainPassword123");
        userForm.setDateOfBirth(LocalDate.of(1990, 1, 15));
    }

    @Test
    void save_shouldReturnUserResponseDTO_andEncodePassword() {
        // Arrange
        String encodedPassword = "encodedPasswordABC";
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn(encodedPassword);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        when(userRepository.save(userCaptor.capture())).thenAnswer(inv -> {
            User user = inv.getArgument(0);
            user.setUserId(1L); // Simulate DB generating an ID
            return user;
        });

        // Act
        UserResponseDTO result = userService.save(userForm);

        // Assert
        verify(passwordEncoder, times(1)).encode("plainPassword123");

        User capturedUser = userCaptor.getValue();
        assertThat(capturedUser.getPassword()).isEqualTo(encodedPassword);
        assertThat(capturedUser.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 1, 15));

        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    void save_whenEmailAlreadyExists_shouldThrowException() {
        // Arrange
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(new User()));

        // Act & Assert
        assertThatThrownBy(() -> userService.save(userForm))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessageContaining("Email 'test@example.com' is already in use");

        verify(userRepository, never()).save(any());
    }

    @Test
    void findById_shouldReturnUserResponseDTO() {
        // Arrange
        User user = new User(userForm);
        user.setUserId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Act
        UserResponseDTO result = userService.findById(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    void update_shouldUpdateFieldsAndReturnDTO() {
        // Arrange
        User existingUser = new User();
        existingUser.setUserId(1L);
        existingUser.setEmail("old@email.com");

        UserForm updateForm = new UserForm();
        updateForm.setEmail("new@email.com");
        updateForm.setDateOfBirth(LocalDate.of(2000, 5, 20));

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        UserResponseDTO result = userService.update(1L, updateForm);

        // Assert
        verify(passwordEncoder, never()).encode(anyString()); // Password was not provided
        assertThat(result.getEmail()).isEqualTo("new@email.com");
        assertThat(result.getDateOfBirth()).isEqualTo(LocalDate.of(2000, 5, 20));
    }
}
