package com.proxy.pay.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import lombok.extern.slf4j.Slf4j;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.Properties;

@Slf4j
@Configuration
public class BatchConfig {

    // private LocalTime batchProcessingTime;
    private Optional<String> batchProcessingCron;
    private String batchProcessingTimeStr;
    private Boolean disabled=false;


    public BatchConfig() {
        loadProperties();
    }

    private void loadProperties() {
        Properties properties = new Properties();
       //  InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties");
        try (InputStream input =  new FileInputStream("config.properties");) {
            properties.load(input);
            disabled = "true".equals( properties.getProperty("batch.processing.disabled") );

            batchProcessingTimeStr = properties.getProperty("batch.processing.time");
            batchProcessingCron = Optional.of (properties.getProperty("batch.processing.cron"));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void reloadConfig() {
        loadProperties();
        log.info("BatchConfig reloaded. SIBTEL is now {}", disabled ? "disabled" : "enabled");
    }

    public boolean isDisabled() {
        return disabled;
    }
   
    public Optional<String> getBatchProcessingCron() {
        return batchProcessingCron;
    }

    public LocalTime getBatchProcessingTime() {
        return LocalTime.parse(batchProcessingTimeStr, DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    @Bean
    public String batchProcessingCronExpression() {

        log.info("SIBTEL is {}", disabled ? "disabled" : "enabled");
        if (disabled)
            return "0 0 0 31 FEB ?";

            
        return batchProcessingCron.orElseGet(() -> {
            LocalTime time = getBatchProcessingTime();
            if (time == null) {
                throw new IllegalArgumentException("batch.processing.time is required if batch.processing.cron is not set.");
            }
            return String.format("%d %d %d * * ?", time.getSecond(), time.getMinute(), time.getHour());
        });
    }
}
