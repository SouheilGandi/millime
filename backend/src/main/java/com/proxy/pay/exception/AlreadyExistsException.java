package com.proxy.pay.exception;


import java.sql.SQLException;
import java.text.MessageFormat;

import org.springframework.http.*;

import com.proxy.pay.config.TranslatorConfig;

/**
 * Missing required data exception
 */
public class AlreadyExistsException extends SQLException {

	private static final long serialVersionUID = -3260745311457353808L;

	public AlreadyExistsException(String code, String message) {
		super(code+message);
	}
	public AlreadyExistsException(String message) {
		super(message);
	}

}
