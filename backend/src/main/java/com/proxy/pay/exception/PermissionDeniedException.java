package com.proxy.pay.exception;

import org.springframework.http.*;

public class PermissionDeniedException extends RestException {

	private static final long serialVersionUID = 1L;

	public PermissionDeniedException(String message) {
		super(HttpStatus.FORBIDDEN,"ERROR_PERMISSION_DENIED",message);
	}
}
