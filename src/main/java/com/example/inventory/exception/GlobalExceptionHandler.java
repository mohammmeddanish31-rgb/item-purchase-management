package com.example.inventory.exception;
import com.example.inventory.entity.*;
import com.example.inventory.service.*;
import com.example.inventory.dto.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.*;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
@ControllerAdvice public class GlobalExceptionHandler {
    // Translate exceptions into safe client responses.
    @ExceptionHandler(ResponseStatusException.class) Object business(ResponseStatusException e,HttpServletRequest r) {
        return response(e.getStatusCode().value(),e.getReason(),r);
    }
    // Translate exceptions into safe client responses.
    @ExceptionHandler(DataIntegrityViolationException.class) Object conflict(Exception e,HttpServletRequest r) {
        return response(409,"Record conflicts with existing data",r);
    }
    // Translate exceptions into safe client responses.
    @ExceptionHandler({org.springframework.http.converter.HttpMessageNotReadableException.class,org.springframework.web.bind.MissingServletRequestParameterException.class,org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class}) Object invalid(Exception e,HttpServletRequest r) {
        return response(400,"Invalid request or field format",r);
    }
    // Translate exceptions into safe client responses.
    @ExceptionHandler(Exception.class) Object unexpected(Exception e,HttpServletRequest r) {
        return response(500,"Unexpected server error",r);
    }
    Object response(int status,String message,HttpServletRequest r) {
        if(r.getRequestURI().startsWith("/api/"))return ResponseEntity.status(status).body(Map.of("message",message));
        ModelAndView m=new ModelAndView("error");
        m.setStatus(HttpStatusCode.valueOf(status));
        m.addObject("message",message);
        return m;
    }
}
