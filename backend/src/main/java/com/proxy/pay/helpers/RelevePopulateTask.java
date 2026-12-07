package com.proxy.pay.helpers;



import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RelevePopulateTask {

	private static final Logger log = LoggerFactory.getLogger(RelevePopulateTask.class);

	private static final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");

	// @Transactional 
	@Scheduled( cron = "0 1 0 * * *")
	public void populate() {
		log.info("RelevePopulateTask started at {}", dateFormat.format(new Date()));



		
	}
}