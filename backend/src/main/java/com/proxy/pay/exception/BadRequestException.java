package com.proxy.pay.exception;


import java.text.MessageFormat;

import org.springframework.http.*;

import com.proxy.pay.config.TranslatorConfig;

/**
 * Missing required data exception
 */
public class BadRequestException extends RestException {

	private static final long serialVersionUID = -3260745311457353808L;

	public BadRequestException(String code, String message) {
		super(HttpStatus.BAD_REQUEST, code, message);
	}

	public BadRequestException(String code, String message, Object data) {
		super(HttpStatus.BAD_REQUEST, code, message, data);
	}

	public BadRequestException(String code, Object... args) {
		super(HttpStatus.BAD_REQUEST, code,   new MessageFormat(TranslatorConfig.toLocale(code)).format(args));
	}

}
