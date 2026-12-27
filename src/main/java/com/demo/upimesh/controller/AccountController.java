package com.demo.upimesh.controller;

import com.demo.upimesh.dto.AccountRequestDto;
import com.demo.upimesh.dto.AccountResponseDto;
import com.demo.upimesh.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private AccountService accountService;
    public AccountController(AccountService accountService){
        this.accountService = accountService;
    }


    @PostMapping
    public ResponseEntity<String> createAccount(@Valid @RequestBody AccountRequestDto accountRequestDto){

        accountService.createAccount(accountRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Account Created");
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponseDto> getAccount(@PathVariable Long id){
        AccountResponseDto accountResponse = accountService.getAccount(id);
        return ResponseEntity.status(HttpStatus.OK).body(accountResponse);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponseDto>> getAllAccounts(){
        List<AccountResponseDto> responseDtos = accountService.getAllAccounts();
        return ResponseEntity.ok(responseDtos);
    }




}
