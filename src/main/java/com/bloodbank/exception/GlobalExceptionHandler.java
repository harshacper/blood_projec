package com.bloodbank.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handleResourceNotFound(ResourceNotFoundException ex) {
        log.error("Resource not found: {}", ex.getMessage());
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(InsufficientBloodStockException.class)
    public ModelAndView handleInsufficientStock(InsufficientBloodStockException ex) {
        log.error("Insufficient blood stock: {}", ex.getMessage());
        ModelAndView mav = new ModelAndView("error/error");
        mav.addObject("errorTitle", "Insufficient Blood Stock");
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(DuplicateDonorException.class)
    public ModelAndView handleDuplicateDonor(DuplicateDonorException ex) {
        log.error("Duplicate donor: {}", ex.getMessage());
        ModelAndView mav = new ModelAndView("error/error");
        mav.addObject("errorTitle", "Duplicate Donor Detected");
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(IllegalStateException.class)
    public ModelAndView handleIllegalState(IllegalStateException ex) {
        ModelAndView mav = new ModelAndView("error/error");
        mav.addObject("errorTitle", "Operation Not Allowed");
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ModelAndView handleGenericException(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("message", "An unexpected error occurred. Please try again.");
        return mav;
    }
}
