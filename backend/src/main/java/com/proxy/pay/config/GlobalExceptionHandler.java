package com.proxy.pay.config;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import jakarta.persistence.PersistenceException;
import jakarta.validation.ValidationException;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import com.proxy.pay.entities.MessageErreurEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.services.MessageErreurService;

import lombok.extern.slf4j.Slf4j;

// BUSINESS Business Exception
// EMAIL Email Exception
// NOTIFY Notification Exception
// SMS Sms Exception
// LOG Log Exception
// QUERY SQL Exception
// CRUD CRUD Exception
// KEYCLOAK
// Keycloak Exception
// JSON Json Exception
// OPER Operation non-supported Exception
@Slf4j
// @ControllerAdvice
public class GlobalExceptionHandler {

    @Autowired
    MessageErreurService messageErreurService;

    @ExceptionHandler(Exception.class)
    public ResponseEntity<List<MessageErreurEntity>> handleException(Exception ex) {

        List<MessageErreurEntity> listOfmsgError = new ArrayList<>();

        listOfmsgError
                .add(new MessageErreurEntity(null, "GLOBAL", 1, "fr", ex.getMessage(), null, null, null, null, null));
        listOfmsgError
                .add(new MessageErreurEntity(null, "GLOBAL", 1, "ar", ex.getMessage(), null, null, null, null, null));
        listOfmsgError
                .add(new MessageErreurEntity(null, "GLOBAL", 1, "en", ex.getMessage(), null, null, null, null, null));

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(listOfmsgError);

    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<List<MessageErreurEntity>> handleHibernateConstraintViolation(
            ConstraintViolationException ex) {
        return handleConstraintViolation(ex);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<List<MessageErreurEntity>> handleAccessDeniedException(AccessDeniedException ex) {
        log.warn("Access Denied: {}", ex.getMessage());

        // Create a structured exception object to retrieve the error message
        MimException mimException = new MimException("KEYCLOAK",
                ExceptionConstantes.KEYCLOAK.ACCESS_DENIED, "");

        // Fetch messages from the database
        List<MessageErreurEntity> errors = messageErreurService.getByMimException(mimException);

        return ResponseEntity.status(ExceptionConstantes.CANAL).body(errors);
    }

    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    public ResponseEntity<List<MessageErreurEntity>> handleDatabaseConstraintViolation(
            org.hibernate.exception.ConstraintViolationException ex) {
        return handleConstraintViolation(ex);

    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<List<MessageErreurEntity>> handleGeneralValidationException(ValidationException ex) {

        MimException mimException = new MimException("CRUD",
                ExceptionConstantes.CRUD.CONSTRAINTE_UK_NON_RESPECTEE,
                "");

        List<MessageErreurEntity> errors = messageErreurService.getByMimException(mimException);

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(errors);

    }

    @ExceptionHandler({ DataIntegrityViolationException.class, PersistenceException.class })
    public ResponseEntity<List<MessageErreurEntity>> handleDataIntegrityViolationException(Exception ex,
            WebRequest request) {
        Throwable rootCause = getRootCause(ex); // Extract deepest cause

        if (rootCause instanceof ConstraintViolationException) {
            ConstraintViolationException cve = (ConstraintViolationException) rootCause;

            // Check if it encapsulates SQLIntegrityConstraintViolationException
            Throwable deeperCause = getRootCause(cve);
            if (deeperCause instanceof SQLIntegrityConstraintViolationException) {
                return handleSQLIntegrityConstraintViolation((SQLIntegrityConstraintViolationException) deeperCause);
            }

            return handleConstraintViolation(cve);
        } else if (rootCause instanceof SQLIntegrityConstraintViolationException) {
            return handleSQLIntegrityConstraintViolation((SQLIntegrityConstraintViolationException) rootCause);
        }

        // If no known cause is found, rethrow
        throw new RuntimeException("Unhandled data integrity violation", ex);
    }

    private Throwable getRootCause(Throwable ex) {
        Throwable cause = ex;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause;
    }

    private ResponseEntity<List<MessageErreurEntity>> handleSQLIntegrityConstraintViolation(
            SQLIntegrityConstraintViolationException sqlEx) {
        String constraintName = getConstraintName(sqlEx.getMessage());
        String fallBackName = "";
        Integer noOrdre = ExceptionConstantes.CRUD.CONSTRAINTE_GENERALE_NON_RESPECTEE;
        if (constraintName == null) {
            fallBackName = getConstraintDescriptionFromConstraint(sqlEx.getMessage());
            noOrdre = ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE;
        }

        if (constraintName != null) {
            String childTable = getChildTableFromConstraint(constraintName);
            String parentTable = getParentTableFromConstraint(constraintName);

            log.warn("SQL Constraint Violation: Child Table={}, Parent Table={}", childTable, parentTable);

            MimException mimException = new MimException("CRUD",
                    ExceptionConstantes.CRUD.CONSTRAINTE_NON_RESPECTEE,
                    childTable,
                    parentTable);

            List<MessageErreurEntity> errors = messageErreurService.getByMimException(mimException);
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(errors);
        }

        List<MessageErreurEntity> errors = messageErreurService.getByMimException(new MimException("CRUD",
                noOrdre));
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(errors);
    }

    private ResponseEntity<List<MessageErreurEntity>> handleConstraintViolation(ConstraintViolationException cve) {
        String constraintName = cve.getConstraintName();
        String tableName = getTableNameFromConstraint(constraintName);
        String constraintDesc = getConstraintDescriptionFromConstraint(constraintName);

        log.warn("Constraint Violation: Table={}, Constraint={}", tableName, constraintDesc);

        MimException mimException = new MimException("CRUD",
                ExceptionConstantes.CRUD.CONSTRAINTE_UK_NON_RESPECTEE,
                tableName,
                constraintDesc);

        List<MessageErreurEntity> errors = messageErreurService.getByMimException(mimException);
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(errors);
    }

    private String getConstraintName(String message) {
        // Regex pattern to extract the constraint name from the error message
        Pattern constraintPattern = Pattern.compile("CONSTRAINT `([^`]+)`"); // Matches CONSTRAINT `constraint_name`
        Matcher matcher = constraintPattern.matcher(message);
        if (matcher.find()) {
            return matcher.group(1); // Returns the constraint name
        }
        return null;
    }

    private String getChildTableFromConstraint(String constraintName) {
        // Assuming the constraint name follows the pattern PREFIX_PARENT_CHILD
        String[] parts = constraintName.split("_");
        if (parts.length >= 3) {
            return parts[parts.length - 1]; // Last part is considered the child table
        }
        return null;
    }

    private String getParentTableFromConstraint(String constraintName) {
        // Assuming the constraint name follows the pattern PREFIX_PARENT_CHILD
        String[] parts = constraintName.split("_");
        if (parts.length >= 3) {
            return parts[parts.length - 2]; // Second to last part is considered the parent table
        }
        return null;
    }

    private String getTableNameFromConstraint(String constraintName) {
        // Extract table name: "x_type_piece_ident" from
        // "x_type_piece_ident.UK_TYPEPIECEIDENT_UNIQUE_CODE"
        return constraintName.split("\\.")[0].replaceAll("^[xyzw]", "").replace("_", " ");
    }

    private String getConstraintDescriptionFromConstraint(String constraintName) {
        // Extract constraint description: "TYPEPIECEIDENT_UNIQUE_CODE" from
        // "x_type_piece_ident.UK_TYPEPIECEIDENT_UNIQUE_CODE"
        return constraintName.split("UK_")[1].replaceAll("[^a-zA-Z\\s]", "");
    }

}
