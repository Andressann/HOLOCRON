package com.imperialfleet.auditor.infrastructure.web;

import com.imperialfleet.auditor.domain.exception.DomainValidationException;
import com.imperialfleet.auditor.domain.exception.PilotAlreadyAssignedException;
import com.imperialfleet.auditor.domain.exception.PilotNotFoundException;
import com.imperialfleet.auditor.domain.exception.PilotNotAssignedException;
import com.imperialfleet.auditor.domain.exception.RankRestrictionException;
import com.imperialfleet.auditor.domain.exception.StarshipNotFoundException;
import com.imperialfleet.auditor.domain.exception.StarshipNotOperationalException;
import com.imperialfleet.auditor.infrastructure.web.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StarshipNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleStarshipNotFound(StarshipNotFoundException ex) {
        return new ErrorResponse("STARSHIP_NOT_FOUND", ex.getMessage(), HttpStatus.NOT_FOUND.value());
    }

    @ExceptionHandler(PilotNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handlePilotNotFound(PilotNotFoundException ex) {
        return new ErrorResponse("PILOT_NOT_FOUND", ex.getMessage(), HttpStatus.NOT_FOUND.value());
    }

    @ExceptionHandler(RankRestrictionException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ErrorResponse handleRankRestriction(RankRestrictionException ex) {
        return new ErrorResponse("RANK_RESTRICTION", ex.getMessage(), HttpStatus.UNPROCESSABLE_ENTITY.value());
    }

    @ExceptionHandler(StarshipNotOperationalException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleStarshipNotOperational(StarshipNotOperationalException ex) {
        return new ErrorResponse("STARSHIP_NOT_OPERATIONAL", ex.getMessage(), HttpStatus.CONFLICT.value());
    }

    @ExceptionHandler(PilotAlreadyAssignedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handlePilotAlreadyAssigned(PilotAlreadyAssignedException ex) {
        return new ErrorResponse("PILOT_ALREADY_ASSIGNED", ex.getMessage(), HttpStatus.CONFLICT.value());
    }

    @ExceptionHandler(PilotNotAssignedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handlePilotNotAssigned(PilotNotAssignedException ex) {
        return new ErrorResponse("PILOT_NOT_ASSIGNED", ex.getMessage(), HttpStatus.CONFLICT.value());
    }

    @ExceptionHandler(DomainValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleDomainValidation(DomainValidationException ex) {
        return new ErrorResponse("VALIDATION_ERROR", ex.getMessage(), HttpStatus.BAD_REQUEST.value());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleIllegalArgument(IllegalArgumentException ex) {
        return new ErrorResponse("BAD_REQUEST", ex.getMessage(), HttpStatus.BAD_REQUEST.value());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleGeneric(Exception ex) {
        return new ErrorResponse("INTERNAL_ERROR", ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
    }
}
