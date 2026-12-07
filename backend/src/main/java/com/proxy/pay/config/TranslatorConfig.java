package com.proxy.pay.config;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Component;

@Component
public class TranslatorConfig {

	private static ResourceBundleMessageSource messageSource;

	// @Autowired
    // TranslatorConfig(ResourceBundleMessageSource messageSource) {
	// 	TranslatorConfig.messageSource = messageSource;
	// }

	public static String toLocale(String msg, Object... args) {
		Locale locale = LocaleContextHolder.getLocale();
		messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
		return messageSource.getMessage(msg, args, locale);
	}

}
