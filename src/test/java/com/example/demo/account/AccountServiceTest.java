package com.example.demo.account;

import com.example.demo.account.dto.AccountRequest;
import com.example.demo.account.dto.AccountResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void createShouldPersistAndReturnResponse() {
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account toSave = invocation.getArgument(0);
            toSave.setId(1L);
            toSave.setCreatedDtime(LocalDateTime.now());
            toSave.setModifiedDtime(LocalDateTime.now());
            return toSave;
        });

        AccountResponse response = accountService.create(new AccountRequest(" John ", "+3725551234"));

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("John");
        assertThat(captor.getValue().getPhoneNr()).isEqualTo("+3725551234");
        assertThat(response.id()).isEqualTo(1L);
    }

    @Test
    void getByIdShouldThrowWhenMissing() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getById(99L))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessage("Account with id 99 was not found");
    }

    @Test
    void updateShouldChangeValuesAndReturnResponse() {
        Account existing = new Account();
        existing.setId(5L);
        existing.setName("Old");
        existing.setPhoneNr("+3721111111");
        existing.setCreatedDtime(LocalDateTime.now().minusDays(1));
        existing.setModifiedDtime(LocalDateTime.now().minusHours(1));

        when(accountRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(accountRepository.save(existing)).thenReturn(existing);

        AccountResponse response = accountService.update(5L, new AccountRequest("New", "+3722222222"));

        assertThat(response.id()).isEqualTo(5L);
        assertThat(response.name()).isEqualTo("New");
        assertThat(response.phoneNr()).isEqualTo("+3722222222");
    }

    @Test
    void deleteShouldThrowWhenMissing() {
        when(accountRepository.existsById(50L)).thenReturn(false);

        assertThatThrownBy(() -> accountService.delete(50L))
                .isInstanceOf(AccountNotFoundException.class);
    }
}
