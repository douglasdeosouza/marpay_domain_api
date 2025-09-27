package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.user.User;
import com.marpay.markpay_domain_api.domain.user.UserForm;
import com.marpay.markpay_domain_api.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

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
        userForm.setUsername("testuser");
        userForm.setEmail("test@example.com");
        userForm.setPassword("plainPassword123");
    }

    @Test
    void save_shouldEncodePasswordBeforeSaving() {
        // Arrange
        String encodedPassword = "encodedPasswordABC";
        when(passwordEncoder.encode(anyString())).thenReturn(encodedPassword);

        // Use ArgumentCaptor to capture the user object passed to the save method
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        when(userRepository.save(userCaptor.capture())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        userService.save(userForm);

        // Assert
        // Verify that the encode method was called exactly once
        verify(passwordEncoder, times(1)).encode("plainPassword123");

        // Get the captured user and assert its properties
        User capturedUser = userCaptor.getValue();
        assertThat(capturedUser.getPassword()).isEqualTo(encodedPassword);
        assertThat(capturedUser.getPassword()).isNotEqualTo("plainPassword123");
    }

    @Test
    void findById_whenUserExists_shouldReturnUser() {
        // Arrange
        User user = new User(userForm);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Act
        User foundUser = userService.findById(1L);

        // Assert
        assertThat(foundUser).isNotNull();
        assertThat(foundUser.getUsername()).isEqualTo("testuser");
    }

    @Test
    void findById_whenUserDoesNotExist_shouldThrowException() {
        // Arrange
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.findById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("User not found with id: 99");
    }

    @Test
    void update_shouldEncodePassword_whenPasswordIsProvided() {
        // Arrange
        User existingUser = new User();
        existingUser.setUserId(1L);
        existingUser.setPassword("oldEncodedPassword");

        UserForm updateForm = new UserForm();
        updateForm.setPassword("newPlainPassword");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode("newPlainPassword")).thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        User updatedUser = userService.update(1L, updateForm);

        // Assert
        verify(passwordEncoder, times(1)).encode("newPlainPassword");
        assertThat(updatedUser.getPassword()).isEqualTo("newEncodedPassword");
    }

    @Test
    void update_shouldNotEncodePassword_whenPasswordIsNotProvided() {
        // Arrange
        User existingUser = new User();
        existingUser.setUserId(1L);
        existingUser.setPassword("oldEncodedPassword");

        UserForm updateForm = new UserForm(); // Password is null
        updateForm.setUsername("newusername");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        User updatedUser = userService.update(1L, updateForm);

        // Assert
        verify(passwordEncoder, never()).encode(anyString());
        assertThat(updatedUser.getPassword()).isEqualTo("oldEncodedPassword");
        assertThat(updatedUser.getUsername()).isEqualTo("newusername");
    }
}
