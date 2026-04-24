package com.example.demo.account;

import com.example.demo.account.dto.AccountRequest;
import com.example.demo.account.dto.AccountResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public AccountResponse create(AccountRequest request) {
        Account account = new Account();
        applyRequest(account, request);
        return toResponse(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public AccountResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public AccountResponse update(Long id, AccountRequest request) {
        Account account = findById(id);
        applyRequest(account, request);
        return toResponse(accountRepository.save(account));
    }

    public void delete(Long id) {
        if (!accountRepository.existsById(id)) {
            throw new AccountNotFoundException(id);
        }
        accountRepository.deleteById(id);
    }

    private Account findById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    private void applyRequest(Account account, AccountRequest request) {
        account.setName(request.name().trim());
        account.setPhoneNr(request.phoneNr());
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getPhoneNr(),
                account.getCreatedDtime(),
                account.getModifiedDtime()
        );
    }
}
