package com.proxy.pay.exception;

import org.springframework.http.*;

public class InternalErrorException extends RestException {

	private static final long serialVersionUID = 1L;

	public InternalErrorException(String msg) {
		super(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", msg);
	}
	
}
