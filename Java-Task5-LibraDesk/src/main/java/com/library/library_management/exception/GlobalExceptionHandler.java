package com.library.library_management.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleNotFound(ResourceNotFoundException exception) {
        ModelAndView view = new ModelAndView("error", HttpStatus.NOT_FOUND);
        view.addObject("status", "404 · Not Found");
        view.addObject("message", exception.getMessage());
        return view;
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handleMissingRoute(NoResourceFoundException exception) {
        ModelAndView view = new ModelAndView("error", HttpStatus.NOT_FOUND);
        view.addObject("status", "404 · Page Not Found");
        view.addObject("message", "The page you requested could not be found.");
        return view;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDenied(AccessDeniedException exception) {
        ModelAndView view = new ModelAndView("access-denied", HttpStatus.FORBIDDEN);
        view.addObject("error", exception.getMessage());
        return view;
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ModelAndView handleBusinessError(RuntimeException exception) {
        ModelAndView view = new ModelAndView("error", HttpStatus.BAD_REQUEST);
        view.addObject("status", "400 · Request could not be completed");
        view.addObject("message", exception.getMessage());
        return view;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpectedError(Exception exception) {
        log.error("Unhandled application error", exception);
        ModelAndView view = new ModelAndView("error", HttpStatus.INTERNAL_SERVER_ERROR);
        view.addObject("status", "500 · Something went wrong");
        view.addObject("message", "An unexpected error occurred. Please try again.");
        return view;
    }
}
