package nl.utwente.ps.inventory.api.email.provider;

import com.microsoft.graph.models.*;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import com.microsoft.graph.users.item.sendmail.SendMailPostRequestBody;
import nl.utwente.ps.inventory.api.email.EmailAttachment;
import nl.utwente.ps.inventory.api.user.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

@Service
@ConditionalOnExpression("${spring.mail.enabled:false} && '${spring.mail.provider}' == 'azure'")
public class AzureEmailProvider implements EmailProvider {

    @Value("${spring.mail.username}")
    private String sender;

    private final GraphServiceClient mailClient;

    @Autowired
    public AzureEmailProvider(GraphServiceClient mailClient) {
        this.mailClient = mailClient;
    }

    public void sendEmail(UserDTO to, String subject, String htmlBody, List<EmailAttachment> attachments) {

        SendMailPostRequestBody sendMailPostRequestBody = new SendMailPostRequestBody();
        Message message = new Message();
        message.setSubject(subject);

        ItemBody body = new ItemBody();
        body.setContentType(BodyType.Html);
        body.setContent(htmlBody);
        message.setBody(body);

        LinkedList<Recipient> toRecipientsList = new LinkedList<>();
        Recipient toRecipients = new Recipient();
        EmailAddress emailAddress = new EmailAddress();
        emailAddress.setAddress(to.getEmail());
        toRecipients.setEmailAddress(emailAddress);
        toRecipientsList.add(toRecipients);
        message.setToRecipients(toRecipientsList);



        List<Attachment> azureAttachments = new ArrayList<>();
        for  (EmailAttachment emailAttachment : attachments) {
            // Create the attachment
            FileAttachment attachment = new FileAttachment();
            attachment.setOdataType("#microsoft.graph.fileAttachment");
            attachment.setName(emailAttachment.getName());
            try {
                attachment.setContentBytes(emailAttachment.getAttachment().getInputStream().readAllBytes());
            } catch (IOException e) {
                System.out.println(e.getMessage());
                // just skip it
                continue;
            }
            attachment.setContentType(emailAttachment.getContentType());


            azureAttachments.add(attachment);
        }


// Set attachments on message
        message.setAttachments(azureAttachments);


        sendMailPostRequestBody.setMessage(message);
        sendMailPostRequestBody.setSaveToSentItems(true);


        mailClient.users().byUserId(sender).sendMail().post(sendMailPostRequestBody);

    }



}
