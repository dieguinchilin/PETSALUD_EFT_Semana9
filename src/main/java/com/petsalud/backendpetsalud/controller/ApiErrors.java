package com.petsalud.backendpetsalud.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.Map;
@RestControllerAdvice public class ApiErrors {
 @ExceptionHandler(ResponseStatusException.class) ResponseEntity<?> status(ResponseStatusException e){return error(e.getStatusCode(),e.getReason()==null?"Solicitud rechazada":e.getReason());}
 @ExceptionHandler(AccessDeniedException.class) ResponseEntity<?> denied(){return error(HttpStatus.FORBIDDEN,"Acceso denegado");}
 @ExceptionHandler(AuthenticationException.class) ResponseEntity<?> auth(){return error(HttpStatus.UNAUTHORIZED,"Credenciales invalidas");}
 @ExceptionHandler({IllegalArgumentException.class,MethodArgumentNotValidException.class,HttpMessageNotReadableException.class,java.time.format.DateTimeParseException.class}) ResponseEntity<?> bad(Exception e){return error(HttpStatus.BAD_REQUEST,"Datos invalidos o incompletos");}
 @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class) ResponseEntity<?> conflict(){return error(HttpStatus.CONFLICT,"Conflicto de datos");}
 private ResponseEntity<?> error(HttpStatusCode s,String m){return ResponseEntity.status(s).body(Map.of("status",s.value(),"message",m));}
}
