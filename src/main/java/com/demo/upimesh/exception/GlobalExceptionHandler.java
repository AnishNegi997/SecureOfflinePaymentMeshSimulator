package com.demo.upimesh.exception;

import com.demo.upimesh.dto.ExceptionResponseDto;
import com.demo.upimesh.model.Account;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler{

    @ExceptionHandler(InvalidAmountException.class)
    public ResponseEntity<ExceptionResponseDto> handleInvalidAmountException(InvalidAmountException invalidAmountException,
                                                                             HttpServletRequest httpServletRequest){
        ExceptionResponseDto exceptionResponseDto = new ExceptionResponseDto(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                invalidAmountException.getMessage(),
                httpServletRequest.getRequestURI()
        );

        return ResponseEntity.badRequest().body(exceptionResponseDto);
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ExceptionResponseDto> handleInsufficientBalanceException(InsufficientBalanceException insufficientBalanceException,
                                                                             HttpServletRequest httpServletRequest){
        ExceptionResponseDto exceptionResponseDto = new ExceptionResponseDto(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(),
                insufficientBalanceException.getMessage(),
                httpServletRequest.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(exceptionResponseDto);
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ExceptionResponseDto> handleAccountNotFoundException(AccountNotFoundException accountNotFoundException,
                                                                               HttpServletRequest httpServletRequest){
        ExceptionResponseDto exceptionResponseDto = new ExceptionResponseDto(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                accountNotFoundException.getMessage(),
                httpServletRequest.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(exceptionResponseDto);
    }

}
