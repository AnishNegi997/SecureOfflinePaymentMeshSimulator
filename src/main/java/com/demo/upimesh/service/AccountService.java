package com.demo.upimesh.service;

import com.demo.upimesh.dto.AccountMapper;
import com.demo.upimesh.dto.AccountRequestDto;
import com.demo.upimesh.dto.AccountResponseDto;
import com.demo.upimesh.exception.AccountNotFoundException;
import com.demo.upimesh.model.Account;
import com.demo.upimesh.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AccountService {

    private AccountRepository accountRepository;
    private AccountMapper accountMapper;

    public AccountService(AccountRepository accountRepository,
                          AccountMapper accountMapper){
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
    }

    public void createAccount(AccountRequestDto accountRequestDto){
        Account account = accountMapper.toEntity(accountRequestDto);
        accountRepository.save(account);
    }

    public AccountResponseDto getAccount(Long id){
        Account account = accountRepository.findById(id).orElseThrow(
                () -> new AccountNotFoundException("No account of this id exists")
        );

        AccountResponseDto responseDto = accountMapper.toDto(account);

        return responseDto;
    }

    public List<AccountResponseDto> getAllAccounts(){
        List<Account> accounts = accountRepository.findAll();

        List<AccountResponseDto> responseDtoList = new ArrayList<>();

        for(Account account : accounts){
            AccountResponseDto responseDto = accountMapper.toDto(account);
            responseDtoList.add(responseDto);
        }

        return responseDtoList;
    }


}
