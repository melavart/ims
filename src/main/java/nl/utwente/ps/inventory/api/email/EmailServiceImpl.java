package nl.utwente.ps.inventory.api.email;

import jakarta.mail.internet.MimeMessage;
import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.borrow.BorrowRequestDTO;
import nl.utwente.ps.inventory.api.borrow.BorrowRequestWithItemsDTO;
import nl.utwente.ps.inventory.api.exception.EmailException;
import nl.utwente.ps.inventory.api.exception.EmailTemplateException;
import nl.utwente.ps.inventory.api.supervisor.SupervisorDTO;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.utils.ReturnDueDate;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.*;

@Service
@Profile("!test")
public class EmailServiceImpl implements EmailService {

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
    private final BorrowItemService borrowItemService;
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
            "logo", new EmailAsset("https://drive.google.com/uc?export=view&id=1W6ReQxRipoovorqQ55n66HZTPp8dxVsQ", "/logo.png", "image/png"),
            "logo_text", new EmailAsset("https://drive.google.com/uc?export=view&id=1_9IlRo6GG_wQZnkSffSLnInXgXSzDS_A", "/logo_text.png", "image/png")
    );
    @Value("${security.jwt.reset-password.expiration-time}")
    private long resetPasswordExpiration;

    @Value("${security.jwt.one-time-password.expiration-time}")
    private long otpPasswordExpiration;

    @Value("${web.address}")
    private String webAddress;


    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public EmailServiceImpl(JavaMailSender emailSender, TemplateEngine templateEngine, UserService userService, BorrowItemService borrowItemService) {
        this.emailSender = emailSender;
        this.templateEngine = templateEngine;
        this.userService = userService;
        this.borrowItemService = borrowItemService;
    }

    private void sendHtmlMessage(UserDTO to, String subject, String htmlBody) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to.getEmail());
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            emailSender.send(message);
        } catch (Exception e) {
            throw new EmailException("Something went wrong while sending the email.", e);
        }
    }

    @Override
    public void sendEmail(EmailDTO email) {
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

    @Override
    public void sendTemplateEmail(TemplateEmailDTO email) {

        UserDTO user = userService.findUserById(email.getUserId());

        // an email should be created, so process for email
        String content = getProcessedTemplateInternal(user, email, true);
        sendHtmlMessage(user, email.getSubject(), content);

    }

    @Override
    public String getProcessedTemplate(UserDTO user, TemplateEmailDTO email) {

        // this call can only be made by the API controller, so process the template for a web browser
        return getProcessedTemplateInternal(user, email, false);
    }

    /**
     * Internal processing of a template unique to this implementation
     *
     * @param email   the template email
     * @param isEmail if the template should be rendered for email or for a web browser
     * @return the processed template
     */
    private String getProcessedTemplateInternal(UserDTO user, TemplateEmailDTO email, boolean isEmail) {

        Context context = new Context();
        for (Map.Entry<String, Object> entry : email.getVariables().entrySet()) {
            context.setVariable(entry.getKey(), entry.getValue());
        }
        context.setVariable("isEmail", isEmail);

        //
        Map<String, String> assets = new HashMap<>();
        for (Map.Entry<String, EmailAsset> entry : emailAssets.entrySet()) {
            if (isEmail) assets.put(entry.getKey(), entry.getValue().emailUrl());
            else assets.put(entry.getKey(), entry.getValue().webUrl());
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
     * Check if the user's email is valid.
     */
    private boolean hasValidEmail(UserDTO user) {
        return validEmails.contains(user.getEmail().toLowerCase());
    }

    @Override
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
        sendTemplateEmail(email);
    }

    @Override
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
        sendTemplateEmail(email);
    }

    @Override
    public void sendBorrowReturnReminder(UserDTO userDTO, Map<ReturnDueDate, List<BorrowItemDTO>> dueItems) {
        // should not be empty
        if (dueItems.isEmpty()) return;


        TemplateEmailDTO email = new TemplateEmailDTO(
                userDTO.getId(),
                "Your borrowed items need to be returned soon.",
                "borrow/reminder",
                Map.of(
                        "dueItems", dueItems
                )
        );
        sendTemplateEmail(email);
    }


    @Override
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
    public void sendBorrowRequestStatusChange(BorrowRequestDTO borrowRequest) {
        UserDTO guest = userService.findUserById(borrowRequest.getGuestId());
        UserDTO employee = userService.findUserById(borrowRequest.getEmployeeId());

        String requestDate = UnixTime.getFormattedDate(borrowRequest.getRequestDate());
        String responseDate = UnixTime.getFormattedDate(borrowRequest.getResponseDate());

        List<BorrowItemDTO> requestedItems = borrowItemService.getAllBorrowItemsByRequestId(borrowRequest.getId());
        if (requestedItems.isEmpty()) return;
        BorrowItemDTO requestedItem = requestedItems.getFirst();
        String returnDate = UnixTime.getFormattedDate(requestedItem.getReturnDate());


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
        sendTemplateEmail(email);
    }

    @Override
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
    public void sendSupervisorStatusChange(SupervisorDTO supervisor) {


        UserDTO employee = userService.findUserById(supervisor.getEmployeeId());
        UserDTO guest = userService.findUserById(supervisor.getGuestId());

        TemplateEmailDTO email = new TemplateEmailDTO(
                guest.getId(),
                "Update on Your Supervisor Request Status",
                "supervisor/status-changed",
                Map.of(
                        "employee", employee
                )
        );
        sendTemplateEmail(email);
    }

    @Override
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
    public void sendLoginCode(UserDTO userDTO, Integer code) {

        Deque<Integer> loginCode = new LinkedList<>();

        // iterate until the stack contains the complete code as seperate digits
        while (code > 0) {
            loginCode.push(code % 10);
            code /= 10;
        }

        System.out.println(loginCode);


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

}
