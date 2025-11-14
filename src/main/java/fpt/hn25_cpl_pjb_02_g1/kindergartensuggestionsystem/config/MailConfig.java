//package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.mail.javamail.JavaMailSenderImpl;
//
//import java.util.Properties;
//
//
// * MailConfig class is responsible for configuring the JavaMailSender bean
// * used for sending emails in the application. It sets up the necessary
// * properties such as SMTP host, port, username, and password, and also
// * enables the required email transport protocols.
// */
//
//@Configuration
//public class MailConfig {
//    @Bean
//    public JavaMailSender javaMailSender() {
//        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
//        mailSender.setHost("smtp.gmail.com");
//        mailSender.setPort(587);
//
//        mailSender.setUsername("tominhthanh75@gmail.com");
//        mailSender.setPassword("cngpdbesrvdhxtbq");
//
//        mailSender.setUsername("hn25.cpl.pjb.02.g1@gmail.com");
//        mailSender.setPassword("ugqudcsynnycvrvo");
//
//        Properties props = mailSender.getJavaMailProperties();
//        props.put("mail.transport.protocol", "smtp");
//        props.put("mail.smtp.auth", "true");
//        props.put("mail.smtp.starttls.enable", "true");
//        props.put("mail.debug", "true");
//
//        return mailSender;
//    }
//}
