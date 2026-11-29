package com.digitalasset.asset.controller;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<?> validation(MethodArgumentNotValidException ex){String message=ex.getBindingResult().getFieldErrors().stream().map(e->e.getField()+": "+e.getDefaultMessage()).findFirst().orElse("Invalid request");return ResponseEntity.badRequest().body(Map.of("status",400,"error","Bad Request","message",message));}
 @ExceptionHandler(ResponseStatusException.class) public ResponseEntity<?> status(ResponseStatusException ex){int code=ex.getStatusCode().value();return ResponseEntity.status(ex.getStatusCode()).body(Map.of("status",code,"error",HttpStatus.valueOf(code).getReasonPhrase(),"message",ex.getReason()==null?"Request failed":ex.getReason()));}
 @ExceptionHandler(MethodArgumentTypeMismatchException.class) public ResponseEntity<?> typeMismatch(MethodArgumentTypeMismatchException ex){return ResponseEntity.badRequest().body(Map.of("status",400,"error","Bad Request","message","Invalid value for parameter '"+ex.getName()+"'"));}
 @ExceptionHandler(HttpMessageNotReadableException.class) public ResponseEntity<?> unreadable(HttpMessageNotReadableException ex){return ResponseEntity.badRequest().body(Map.of("status",400,"error","Bad Request","message","Malformed or missing JSON request body"));}
}
