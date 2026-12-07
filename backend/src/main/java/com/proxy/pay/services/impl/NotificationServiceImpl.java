package com.proxy.pay.services.impl;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.proxy.pay.ProxyPayApplication.MQTTPush;
import com.proxy.pay.entities.NotificationEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.Mail;
import com.proxy.pay.repositories.NotificationRepository;
import com.proxy.pay.services.NotificationService;
import com.vonage.client.VonageClient;
import com.vonage.client.sms.MessageStatus;
import com.vonage.client.sms.SmsSubmissionResponse;
import com.vonage.client.sms.messages.TextMessage;

import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import java.time.format.DateTimeFormatter;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import javax.net.ssl.HttpsURLConnection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;

@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private String entityName = "notification";
    // private static final String DATE_FORMAt = "dd/MM/yyyy";

    @Autowired
    NotificationRepository notificationRepository;

    class NotifTask implements Callable<String> {
        private NotificationEntity notif;
    
        public NotifTask(NotificationEntity notif)
        {
           this.notif=notif;
        }
    
        public  String call() throws Exception
        {
            notificationRepository.save(notif);
            process(notif,true);

            return "Succé";
        }
    }


    @Override
    public NotificationEntity patch(Long id, Map<String, Object> updates) throws Exception{
          

            NotificationEntity entityToPatch = notificationRepository.findById(id)
            //     .orElseThrow(() -> new Exception("Unable to find " + entityName + " with id " + id));
                .orElseThrow(() -> new MimException("CRUD",1,entityName, id.toString()));



                ///throw new BusinessException("CONF",4);

                updates.forEach((key, value) -> {
                    switch (key) {
                        case "lue":
                        entityToPatch.setLue(  value.equals("true"));
                            break;
                        case "field2":
                       // entityToPatch.setField2((String) value);
                            break;
                        // Add more cases for other fields if needed
                        default:
                            // Ignore unknown fields or throw an exception
                            break;
                    }
                });                
    
        return notificationRepository.save(entityToPatch);
    
    }


    public void processTask(NotificationEntity notif,boolean... save) {

        NotifTask task = new NotifTask(notif);


        ExecutorService executorService = Executors.newSingleThreadExecutor();
        // Future<String> result=
         executorService.submit(task);

    }

    @Autowired
    JavaMailSender mailSender;

    public void process(NotificationEntity notif,boolean... save) {
        switch (notif.getMethode()) {
            case "SMS":
                notifierBySMS(notif,save);
                break;

            case "EMAIL":

                notifierByEmail(notif,save);
                break;
            case "USER":

                notifierByMQTT(notif);
            break;
                

        }
    }

    @Autowired
    ApplicationContext context;

    @Override
    public void notifierByMQTT(NotificationEntity notif ) {

        MQTTPush gateway = context.getBean(MQTTPush.class);

        gateway.sendToMQTTTopic("/notif/"+ notif.getDestinataire(),"NEW");
    }

    public void sendEmail(Mail mail) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();

        try {

            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, true);

            mimeMessageHelper.setSubject(mail.getMailSubject());
            mimeMessageHelper.setFrom(new InternetAddress(mail.getMailFrom(), "Millime.com"));
            mimeMessageHelper.setTo(mail.getMailTo());
            mimeMessageHelper.setText(mail.getMailContent());

            if (mail.getAttachments()!=null)
            for (File f: mail.getAttachments() )
                    mimeMessageHelper.addAttachment(f.getName(), f);


            mailSender.send(mimeMessageHelper.getMimeMessage());

        } catch (MessagingException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void notifierByEmail(NotificationEntity notif,boolean... save) {

        Mail mail = new Mail();
        //mail.setMailFrom("noreply@example.com");
        mail.setMailFrom("noreply@example.com");

        mail.setMailTo(notif.getDestinataire());
        mail.setMailSubject(notif.getSubject());
        mail.setMailContent(notif.getMessage());

       // List<File> attachments =new ArrayList<>();

        
        mail.setAttachments(notif.getAttachments());
        //mail.

        sendEmail(mail);

    }

    @Value("${sms.apiKey}")
    String apiKey;

    @Value("${sms.apiSecret}")
    String apiSecret;

    @Override
    public void notifierBySMS(NotificationEntity notif,boolean... save) {

        notifierBySMSTunisie(notif);

    }

    public void notifierBySMSVonage(NotificationEntity notif) {

        if (notif.getMethode().equals("SMS")) {
            // VonageClient client =
            // VonageClient.builder().apiKey("2e6f1d06").apiSecret("EsHpEaU3UJlF8y8O").build();
            // //44122424
            // VonageClient.builder().apiKey("2e6f1d06").apiSecret("blw6PKEWSjZ73FLh").build();
            VonageClient client = VonageClient.builder().apiKey(apiKey).apiSecret(apiSecret).build(); // nmber 93048710
            TextMessage message = new TextMessage("Millime sms", // VONAGE_BRAND_NAME,
                    notif.getDestinataire(), // TO_NUMBER,
                    notif.getMessage());

            SmsSubmissionResponse response = client.getSmsClient().submitMessage(message);

            if (response.getMessages().get(0).getStatus() == MessageStatus.OK) {
                System.out.println("Message sent successfully. " + response.getMessages());
            } else {
                System.out.println("Message failed with error: " + response.getMessages().get(0).getErrorText());
            }
        }
    }

    @Override
    public NotificationEntity create(NotificationEntity entity) throws Exception {

        return notificationRepository.save(entity);    }

    @Override
    public NotificationEntity update(Long id, NotificationEntity entity) throws Exception {

        return null;
    }

    @Override
    public boolean delete(Long id) throws Exception {

        return true;
    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        return true;

    }

    @Override
    public NotificationEntity getOne(Long id) throws Exception {

        return null;
    }

    @Override
    public List<NotificationEntity> getAll() {

        List<NotificationEntity> listNotification = new ArrayList<NotificationEntity>();
        notificationRepository.findAll().forEach(listNotification::add);
        return listNotification;

    }

    @Override
    public Page<NotificationEntity> getAll(Pageable pageable) {

        return null;
    }

    public void notifierBySMSTunisie(NotificationEntity notif) {

        try {

            DateTimeFormatter dtfDate = DateTimeFormatter.ofPattern("yyyy/MM/dd");
            DateTimeFormatter dtfTime = DateTimeFormatter.ofPattern("HH:mm:ss");
            LocalDateTime localDateTime = LocalDateTime.now();

            String myMobile = notif.getDestinataire(); // "21693048710";
            String mySms = notif.getMessage(); // "Hello word";
            String mySender = "TunSMS+Test"; // "Millime";
            String myDate = localDateTime.format(dtfDate); // "06/06/2022";
            String myTime = localDateTime.format(dtfTime); // "15:29";
            String MYKEY = apiSecret;

            String params = "fct=sms&key=MYKEY&mobile=216XXXXXXXX&sms=Hello+World&sender=YYYYYYY";
            String origin = "https://www.tunisiesms.tn/client/Api/Api.aspx?";

            System.out.println(mySms);

            params = params.replace("216XXXXXXXX", myMobile);
            params = params.replace("Hello+World", URLEncoder.encode(mySms, StandardCharsets.UTF_8));
            params = params.replace("YYYYYYY", mySender);
            params = params.replace("jj/mm/aaaa", myDate);
            params = params.replace("hh:mm:ss", myTime);
            params = params.replace("MYKEY", MYKEY);

            System.out.println(params);

            String Url_str = origin + params;
            Url_str = origin + params;

            System.out.println(Url_str);
            System.out.println(Url_str.length());

            URL myURL = new URL(Url_str);

            HttpsURLConnection myURLConnection = (HttpsURLConnection) myURL.openConnection();
            myURLConnection.connect();

            BufferedReader br = null;
            if (100 <= myURLConnection.getResponseCode() && myURLConnection.getResponseCode() <= 399) {
                br = new BufferedReader(new InputStreamReader(myURLConnection.getInputStream()));
            } else {
                br = new BufferedReader(new InputStreamReader(myURLConnection.getErrorStream()));
            }
            String strCurrentLine;
            while ((strCurrentLine = br.readLine()) != null) {
                System.out.println(strCurrentLine);
            }

        } catch (MalformedURLException e) {
            // new URL() failed
            System.out.println("MalformedURLException");
        } catch (IOException e) {
            // openConnection() failed
            e.printStackTrace();
        }
    }

}