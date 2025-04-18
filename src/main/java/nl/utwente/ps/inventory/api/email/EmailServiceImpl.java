package nl.utwente.ps.inventory.api.email;

import jakarta.mail.internet.MimeMessage;
import jakarta.validation.constraints.Email;
import lombok.NonNull;
import nl.utwente.ps.inventory.api.borrow.*;
import nl.utwente.ps.inventory.api.exception.EmailException;
import nl.utwente.ps.inventory.api.exception.EmailTemplateException;
import nl.utwente.ps.inventory.api.supervisor.SupervisorDTO;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.utils.ReturnDueDate;
import nl.utwente.ps.inventory.utils.UnixTime;
import nl.utwente.ps.inventory.utils.ical.Calendar;
import nl.utwente.ps.inventory.utils.ical.ICalGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.activation.DataSource;
import javax.mail.util.ByteArrayDataSource;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@Profile("!test")
public class EmailServiceImpl implements EmailService {

    public static final String CONTENT_TYPE_PNG = "image/png";
    public static final String CONTENT_TYPE_CALENDAR = "text/calendar";

    /**
     * List containing all emails that can be used to send emails to.
     * If an email is given that is not in this list, no email will be sent.
     * TODO remove this when we start to use valid users
     */
    private static final List<String> validEmails = List.of(
            "l.alfing@student.utwente.nl",
            "n.z.guldali@student.utwente.nl",
            "r.t.g.hannink@student.utwente.nl",
            "duongthuhuyen@student.utwente.nl",
            "m.vartic@student.utwente.nl",
            "j.b.hebbink@student.utwente.nl"
    );

    private final JavaMailSender emailSender;
    private final TemplateEngine templateEngine;

    private final UserService userService;
    /**
     * Map containing all the available email assets
     * TODO change the URL's to those of our site
     *
     * <p>
     * To add drive links:
     * <ul>
     *      <li>Copy a public share emailUrl (e.g. https://drive.google.com/file/d/1W6ReQxRipoovorqQ55n66HZTPp8dxVsQ/view?usp=drive_link)</li>
     *      <li>Get the id (the part in between /d/.../view)</li>
     *      <li>Put the ID in the following URL: https://drive.google.com/uc?export=view&id=...</li>
     * </ul>
     */
    private final Map<String, EmailAsset> emailAssets = Map.of(
            "logo", new EmailAsset("https://drive.google.com/uc?export=view&id=1W6ReQxRipoovorqQ55n66HZTPp8dxVsQ", CONTENT_TYPE_PNG),
            "logo_text", new EmailAsset("https://drive.google.com/uc?export=view&id=1_9IlRo6GG_wQZnkSffSLnInXgXSzDS_A", CONTENT_TYPE_PNG)
    );
    private final BorrowRequestService borrowRequestService;
    private final BorrowItemService borrowItemService;
    @Value("${security.jwt.reset-password.expiration-time}")
    private long resetPasswordExpiration;

    @Value("${security.jwt.one-time-password.expiration-time}")
    private long otpPasswordExpiration;

    @Value("${web.address}")
    private String webAddress;


    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public EmailServiceImpl(JavaMailSender emailSender, TemplateEngine templateEngine, UserService userService, BorrowRequestService borrowRequestService, BorrowItemService borrowItemService) {
        this.emailSender = emailSender;
        this.templateEngine = templateEngine;
        this.userService = userService;
        this.borrowRequestService = borrowRequestService;
        this.borrowItemService = borrowItemService;
    }

    /**
     * Send an email with an HTML body
     * @param to to who the email should be sent
     * @param subject the subject of the email
     * @param htmlBody the body of the message
     */
    private void sendHtmlEmail(UserDTO to, String subject, String htmlBody, List<EmailAttachment> attachments) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to.getEmail());
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            for (EmailAttachment attachment : attachments) {
                helper.addAttachment(attachment.name, attachment.attachment, attachment.contentType);
            }

            emailSender.send(message);
        } catch (Exception e) {
            throw new EmailException("Something went wrong while sending the email.", e);
        }
    }

    /**
     * Send an email using a template
     *
     * @param email the email information
     */
    private void sendTemplateEmail(TemplateEmailDTO email) {
        sendTemplateEmail(email, List.of());
    }

    /**
     * Send an email using a template with attachments
     *
     * @param email the email information
     */
    private void sendTemplateEmail(TemplateEmailDTO email, List<EmailAttachment> attachments) {

        UserDTO user = userService.findUserById(email.getUserId());

        // an email should be created, so process for email
        String content = getProcessedTemplate(user, email);
        sendHtmlEmail(user, email.getSubject(), content, attachments);

    }

    /**
     * Get the content of a processed HTML template which can be sent to a user over email
     *
     * @param email   the template email
     * @return the processed template
     */
    private String getProcessedTemplate(UserDTO user, TemplateEmailDTO email) {

        Context context = new Context();
        for (Map.Entry<String, Object> entry : email.getVariables().entrySet()) {
            context.setVariable(entry.getKey(), entry.getValue());
        }

        Map<String, String> assets = new HashMap<>();
        for (Map.Entry<String, EmailAsset> entry : emailAssets.entrySet()) {
            assets.put(entry.getKey(), entry.getValue().emailUrl());
        }

        context.setVariable("assets", assets);
        context.setVariable("subject", email.getSubject());
        context.setVariable("user", user);
        context.setVariable("address", webAddress);


        try {
            return templateEngine.process(email.getTemplate(), context);
        } catch (Exception e) {
            throw new EmailTemplateException(email.getTemplate(), e);
        }
    }

    /**
     * Generates an ICS calendar attachment containing the borrow item return dates
     * @param userId the user that borrowed the items
     * @return the generated email attachment
     */
    private EmailAttachment getBorrowItemCalendarAttachment(Integer userId) {
        List<BorrowItemDTO> borrowItems = borrowItemService.getBorrowedItemsByUser(userId, true);
        Calendar calendar = ICalGenerator.getReturnReminderCalendar(borrowItems);

        byte[] contents = calendar.generate().getBytes(StandardCharsets.UTF_8);

        return new EmailAttachment("return_dates.ics", new ByteArrayResource(contents), CONTENT_TYPE_CALENDAR);
    }

    /**
     * Generates an ICS calendar attachment containing the borrow item return dates
     * @param userId the user that borrowed the items
     * @param returnedItems the items that have been returned
     * @return the generated email attachment
     */
    private EmailAttachment getBorrowItemCalendarAttachment(Integer userId, List<BorrowItemDTO> returnedItems) {

        List<BorrowItemDTO> borrowItems = borrowItemService.getBorrowedItemsByUser(userId, true);
        Calendar calendar = ICalGenerator.getReturnReminderCalendar(borrowItems, returnedItems);

        byte[] contents = calendar.generate().getBytes(StandardCharsets.UTF_8);

        return new EmailAttachment("return_dates.ics", new ByteArrayResource(contents), CONTENT_TYPE_CALENDAR);
    }

    @Override
    @Async
    public void sendMessage(EmailDTO email) {
        UserDTO user = userService.findUserById(email.getUserId());

        // create the welcome template email
        TemplateEmailDTO template = new TemplateEmailDTO(
                user.getId(),
                email.getSubject(),
                "user/message",
                Map.of("message", email.getMessage())
        );

        sendTemplateEmail(template);
    }

    /**
     * Check if the user's email is valid.
     */
    private boolean hasValidEmail(UserDTO user) {
        // TODO REMOVE THIS

        return validEmails.contains(user.getEmail().toLowerCase());
    }

    @Override
    @Async
    public void sendWelcome(UserDTO userDTO) {
        if (!hasValidEmail(userDTO)) return;

        // create the welcome template email
        TemplateEmailDTO email = new TemplateEmailDTO(
                userDTO.getId(),
                "Welcome to the PS Inventory System",
                "user/welcome",
                Map.of()
        );

        // send the template
        sendTemplateEmail(email);
    }

    @Override
    @Async
    public void sendForgotPassword(UserDTO userDTO, String token) {
        if (!hasValidEmail(userDTO)) return;

        long minutes = resetPasswordExpiration / 60000;

        TemplateEmailDTO email = new TemplateEmailDTO(
                userDTO.getId(),
                "Reset your password",
                "user/password-reset",
                Map.of(
                        "token", token,
                        "expirationTime", minutes
                )
        );

        sendTemplateEmail(email);
    }

    @Override
    @Async
    public void sendPasswordChanged(UserDTO userDTO) {
        TemplateEmailDTO email = new TemplateEmailDTO(
                userDTO.getId(),
                "Your password has been changed",
                "user/password-changed",
                Map.of()
        );

        sendTemplateEmail(email);
    }


    @Override
    @Async
    public void sendRoleChanged(UserDTO userDTO) {
        TemplateEmailDTO email = new TemplateEmailDTO(
                userDTO.getId(),
                "Your role has changed",
                "user/role-changed",
                Map.of()
        );
        sendTemplateEmail(email);
    }

    @Override
    @Async
    public void sendBorrowed(UserDTO userDTO, List<BorrowItemDTO> borrowedItems) {
        // should not be empty
        if (borrowedItems.isEmpty()) return;

        BorrowItemDTO borrowedItem = borrowedItems.getFirst();
        String borrowDate = UnixTime.getFormattedDate(borrowedItem.getBorrowDate());
        String returnDate = UnixTime.getFormattedDate(borrowedItem.getBorrowedUntil());


        TemplateEmailDTO email = new TemplateEmailDTO(
                userDTO.getId(),
                "You have borrowed new items",
                "borrow/borrowed",
                Map.of(
                        "items", borrowedItems,
                        "borrowDate", borrowDate,
                        "returnDate", returnDate
                )
        );

        // send the email with attachments
        List<EmailAttachment> attachments = List.of(getBorrowItemCalendarAttachment(userDTO.getId()));
        sendTemplateEmail(email, attachments);
    }

    @Override
    @Async
    public void sendReturned(UserDTO userDTO, List<BorrowItemDTO> returnedItems) {
        // should not be empty
        if (returnedItems.isEmpty()) return;

        BorrowItemDTO returnedItem = returnedItems.getFirst();
        String returnDate = UnixTime.getFormattedDate(returnedItem.getBorrowDate());

        TemplateEmailDTO email = new TemplateEmailDTO(
                userDTO.getId(),
                "You have returned borrowed items",
                "borrow/returned",
                Map.of(
                        "items", returnedItem,
                        "returnDate", returnDate
                )
        );

        // send the email with attachments
        List<EmailAttachment> attachments = List.of(getBorrowItemCalendarAttachment(userDTO.getId(), returnedItems));
        sendTemplateEmail(email, attachments);
    }

    @Override
    @Async
    public void sendBorrowReturnReminder(UserDTO userDTO, Map<ReturnDueDate, List<BorrowItemDTO>> dueItems) {
        // should not be empty
        if (dueItems.isEmpty()) return;

        // create single list with all items
        List<BorrowItemDTO> items = new ArrayList<>();
        for(List<BorrowItemDTO> i : dueItems.values()) {
            items.addAll(i);
        }

        // map all items to the formatted borrowed until date
        Map<Integer, String> returnDates = new HashMap<>();
        for (BorrowItemDTO item : items) {
            returnDates.put(item.getItemId(), UnixTime.getFormattedDate(item.getBorrowedUntil()));
        }


        TemplateEmailDTO email = new TemplateEmailDTO(
                userDTO.getId(),
                "Your borrowed items need to be returned soon.",
                "borrow/reminder",
                Map.of(
                        "dueItems", dueItems,
                        "returnDates", returnDates
                )
        );



        // send the email with attachments
        List<EmailAttachment> attachments = List.of(getBorrowItemCalendarAttachment(userDTO.getId()));
        sendTemplateEmail(email, attachments);
    }


    @Override
    @Async
    public void sendBorrowRequested(BorrowRequestWithItemsDTO borrowRequestWithItems) {
        BorrowRequestDTO borrowRequest = borrowRequestWithItems.getBorrowRequest();
        UserDTO guest = userService.findUserById(borrowRequest.getGuestId());
        UserDTO employee = userService.findUserById(borrowRequest.getEmployeeId());

        String requestDate = UnixTime.getFormattedDate(borrowRequest.getRequestDate());


        // should not be empty
        List<BorrowItemDTO> requestedItems = borrowRequestWithItems.getBorrowedItems();
        if (requestedItems.isEmpty()) return;
        BorrowItemDTO requestedItem = requestedItems.getFirst();
        String returnDate = UnixTime.getFormattedDate(requestedItem.getReturnDate());

        TemplateEmailDTO guestEmail = new TemplateEmailDTO(
                guest.getId(),
                "You have requested items to borrow",
                "borrow/request/created-to-guest",
                Map.of(
                        "employee", employee,
                        "items", requestedItems,
                        "requestDate", requestDate,
                        "returnDate", returnDate
                )
        );
        sendTemplateEmail(guestEmail);

        TemplateEmailDTO employeeEmail = new TemplateEmailDTO(
                employee.getId(),
                guest.getFullName() + " has requested items to borrow",
                "borrow/request/created-to-employee",
                Map.of(
                        "guest", guest,
                        "items", requestedItems,
                        "requestDate", requestDate,
                        "returnDate", returnDate
                )
        );
        sendTemplateEmail(employeeEmail);
    }

    @Override
    @Async
    public void sendBorrowRequestStatusChange(BorrowRequestDTO borrowRequest) {
        UserDTO guest = userService.findUserById(borrowRequest.getGuestId());
        UserDTO employee = userService.findUserById(borrowRequest.getEmployeeId());

        String requestDate = UnixTime.getFormattedDate(borrowRequest.getRequestDate());
        String responseDate = UnixTime.getFormattedDate(borrowRequest.getResponseDate());

        List<BorrowItemDTO> requestedItems = borrowRequestService.getAllBorrowItemsByRequestId(borrowRequest.getId());

        // denied requests do not need a return date
        String returnDate = "N/A";
        if (!requestedItems.isEmpty()) {
            BorrowItemDTO requestedItem = requestedItems.getFirst();
            returnDate = UnixTime.getFormattedDate(requestedItem.getReturnDate());
        }


        TemplateEmailDTO email = new TemplateEmailDTO(
                guest.getId(),
                "Update on Your Borrow Request Status",
                "borrow/request/status-changed",
                Map.of(
                        "employee", employee,
                        "requestDate", requestDate,
                        "responseDate", responseDate,
                        "returnDate", returnDate,
                        "items", requestedItems
                )
        );

        // add calendar attachment for the borrowed items when approved
        List<EmailAttachment> attachments = new ArrayList<>();
        if (borrowRequest.getStatus() == ResponseStatus.APPROVED && !requestedItems.isEmpty()) {
            attachments.add(getBorrowItemCalendarAttachment(borrowRequest.getGuestId()));
        }

        sendTemplateEmail(email, attachments);
    }

    @Override
    @Async
    public void sendSupervisorRequested(SupervisorDTO supervisor) {

        UserDTO requester = userService.findUserById(supervisor.getGuestId());

        TemplateEmailDTO email = new TemplateEmailDTO(
                supervisor.getEmployeeId(),
                "You have received a new supervisor request",
                "supervisor/requested",
                Map.of(
                        "guest", requester
                )
        );
        sendTemplateEmail(email);
    }

    @Override
    @Async
    public void sendSupervisorStatusChange(SupervisorDTO supervisor) {


        UserDTO employee = userService.findUserById(supervisor.getEmployeeId());
        UserDTO guest = userService.findUserById(supervisor.getGuestId());

        TemplateEmailDTO email = new TemplateEmailDTO(
                guest.getId(),
                "Update on Your Supervisor Request Status",
                "supervisor/status-changed",
                Map.of(
                        "employee", employee,
                        "request", supervisor
                )
        );
        sendTemplateEmail(email);
    }

    @Override
    @Async
    public void sendSupervisorRemoved(Integer userId, SupervisorDTO supervisor) {
        TemplateEmailDTO email;

        UserDTO employee = userService.findUserById(supervisor.getEmployeeId());
        UserDTO guest = userService.findUserById(supervisor.getGuestId());

        if (userId.equals(supervisor.getGuestId())) {
            // guest removed it

            email = new TemplateEmailDTO(
                    employee.getId(),
                    "Supervisor Relationship Update",
                    "supervisor/removed-by-guest",
                    Map.of(
                            "guest", guest
                    )
            );
            sendTemplateEmail(email);


        } else if (userId.equals(supervisor.getEmployeeId())) {
            // employee removed it

            email = new TemplateEmailDTO(
                    guest.getId(),
                    "Supervisor Relationship Update",
                    "supervisor/removed-by-employee",
                    Map.of(
                            "employee", employee
                    )
            );
            sendTemplateEmail(email);
        }

        // other cases are ignored, since they are (probably) not possible
    }

    @Override
    @Async
    public void sendLoginCode(UserDTO userDTO, Integer code) {

        Deque<Integer> loginCode = new LinkedList<>();

        // iterate until the stack contains the complete code as seperate digits
        while (code > 0) {
            loginCode.push(code % 10);
            code /= 10;
        }

        TemplateEmailDTO email = new TemplateEmailDTO(
                userDTO.getId(),
                "Your login code",
                "user/login-code",
                Map.of(
                        "code", loginCode.stream().toList(),
                        "expirationTime", otpPasswordExpiration / 60000
                )
        );
        sendTemplateEmail(email);

    }

    /**
     * Record containing some information about an email assets
     *
     * @param emailUrl    the URL of the asset
     * @param contentType the content type of the asset
     */
    record EmailAsset(String emailUrl, String contentType) {
    }

    record EmailAttachment(String name, InputStreamSource attachment, String contentType) {}
}
