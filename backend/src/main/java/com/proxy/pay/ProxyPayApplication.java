package com.proxy.pay;


import java.net.InetAddress;
import java.util.List;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;

import com.proxy.pay.entities.BlackListEntity;
import com.proxy.pay.helpers.ExcelHelper;
import com.proxy.pay.repositories.BlackListRepository;
import lombok.extern.slf4j.Slf4j;

import org.springframework.context.annotation.Bean;
import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.messaging.MessageChannel;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.integration.mqtt.support.MqttHeaders;

// @EnableJpaRepositories(basePackages = "com.proxy.pay.repositories",
//     repositoryFactoryBeanClass = EncryptedRepositoryFactoryBean.class)
@SpringBootApplication
// @EnableFeignClients

//@EnableSwagger2
//@Import(SwaggerConfiguration.class)
@EnableScheduling
@Slf4j
public class ProxyPayApplication {
	private static final int PORT = 8888;
    private static final int BUFFER_SIZE = 1024;

	// @Bean
    // public Docket api() { 
    //     return new Docket(DocumentationType.SWAGGER_2)  
    //       .select()                                  
    //       .apis(RequestHandlerSelectors.any())              
    //       .paths(PathSelectors.any())                          
    //       .build();                                           
    // }


	// @Bean
	// public WebMvcConfigurer corsConfigurer() {
	// 	return new WebMvcConfigurerAdapter() {
	// 	    @Override
	// 	    public void addCorsMappings(CorsRegistry registry) {
	// 		registry.addMapping("/**");
	// 	    }
	// 	};
	// }
	
	// @Bean(name = "multipartResolver")
	// public CommonsMultipartResolver multipartResolver() {
	//     CommonsMultipartResolver multipartResolver = new CommonsMultipartResolver();
	//     multipartResolver.setMaxUploadSize(100000);
	//     return multipartResolver;
	// }

	@Bean(name = "multipartResolver")
	public StandardServletMultipartResolver multipartResolver() {
	    StandardServletMultipartResolver multipartResolver = new StandardServletMultipartResolver();
	   // multipartResolver.setMaxUploadSize(100000);
	    return multipartResolver;
	}

	public static void main(String[] args) {
        //System.setProperty("java.net.preferIPv4Stack", "127.0.0.1");
		SpringApplication.run(ProxyPayApplication.class, args);
        
	}

	@Autowired
	BlackListRepository repo;   

@Bean
public CommandLineRunner commandLineRunner(ServerProperties serverProperties) {
    return (args) -> {
        String address;
        if (serverProperties.getAddress() != null) {
            address = serverProperties.getAddress().getHostAddress();
        } else {
            address = InetAddress.getLocalHost().getHostAddress(); // Get local machine address
        }

        int port = serverProperties.getPort();

        log.info("Prefer IPv4 Stack: {}", System.getProperty("java.net.preferIPv4Stack"));
        log.info("Server started and listening on {}:{}", address, port);
    };
}




    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        MqttConnectOptions options = new MqttConnectOptions();
        options.setServerURIs(new String[] { System.getenv().getOrDefault("MQTT_URL", "tcp://localhost:1883") });
        factory.setConnectionOptions(options);
        return factory;
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttOutboundChannel")
    public MqttPahoMessageHandler mqttOutbound() {
        MqttPahoMessageHandler messageHandler =
                       new MqttPahoMessageHandler("testClient", mqttClientFactory());
        messageHandler.setAsync(true);
        messageHandler.setDefaultTopic("/mime");
        
        return messageHandler;
    }

    @Bean
    public MessageChannel mqttOutboundChannel() {
        return new DirectChannel();
    }
    
    @MessagingGateway(defaultRequestChannel = "mqttOutboundChannel")
    public interface MQTTPush {

        void sendToMQTT(String data);

        void sendToMQTTTopic(@Header(MqttHeaders.TOPIC) String topic, String data);


    }
   
}
