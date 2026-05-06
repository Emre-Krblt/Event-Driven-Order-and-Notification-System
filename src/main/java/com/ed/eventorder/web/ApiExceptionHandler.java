package com.ed.eventorder.web;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ed.eventorder.product.InsufficientStockException;
import com.ed.eventorder.product.ProductNotFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler({ InsufficientStockException.class, ProductNotFoundException.class, IllegalArgumentException.class })
	public ResponseEntity<ApiError> badRequest(RuntimeException ex) {
		return ResponseEntity.badRequest().body(new ApiError(Instant.now(), HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex) {
		String message = ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();
		return ResponseEntity.badRequest().body(new ApiError(Instant.now(), HttpStatus.BAD_REQUEST.value(), message));
	}

	public record ApiError(Instant timestamp, int status, String message) {
	}
}
