package nl.utwente.ps.inventory.config;

import com.azure.identity.ClientSecretCredential;
import com.azure.identity.ClientSecretCredentialBuilder;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class MailConfig {

    @Value("${spring.mail.host}")
    private String smtpHost;

    @Value("${spring.mail.username}")
    private String smtpUsername;

    @Value("${spring.mail.password}")
    private String smtpPassword;

    @Value("${microsoft.azure.client-id}")
    private String azureClientId;

    @Value("${microsoft.azure.tenant-id}")
    private String azureTenantId;

    @Value("${microsoft.azure.client-secret}")
    private String azureClientSecret;


    @Bean
    @ConditionalOnExpression("${spring.mail.enabled:false} && '${spring.mail.provider}' == 'smtp'")
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(smtpHost); // Set your mail server

        mailSender.setUsername(smtpUsername); // Set your username
        mailSender.setPassword(smtpPassword); // Set your password

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.port", "25");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.debug", "true");

        return mailSender;
    }

    @Bean
    @ConditionalOnExpression("${spring.mail.enabled:false} && '${spring.mail.provider}' == 'azure'")
    public GraphServiceClient mailClient() {
        ClientSecretCredential credential= new ClientSecretCredentialBuilder().clientId(azureClientId)
                .tenantId(azureTenantId)
                .clientSecret(azureClientSecret).build();
        return new GraphServiceClient(credential, "https://graph.microsoft.com/.default");
    }

}