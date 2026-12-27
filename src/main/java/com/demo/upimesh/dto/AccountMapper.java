package com.demo.upimesh.dto;

import com.demo.upimesh.model.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public Account toEntity (AccountRequestDto accountRequestDto){
        Account account = new Account(
                accountRequestDto.getVpa(),
                accountRequestDto.getHolderName(),
                accountRequestDto.getBalance()
        );

        return account;
    }

    public AccountResponseDto toDto(Account account){

        AccountResponseDto responseDto = new AccountResponseDto(
                account.getId(),
                account.getVpa(),
                account.getHolderName(),
                account.getBalance()
        );

        return responseDto;
    }


}
