package nl.utwente.ps.inventory.api.user;

import jakarta.servlet.http.HttpServletRequest;
import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.exception.*;
import nl.utwente.ps.inventory.api.role.RoleDTO;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.mappers.RoleMapper;
import nl.utwente.ps.inventory.mappers.UserMapper;
import nl.utwente.ps.inventory.middleware.JwtService;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    // <email, <token, expireDate>>
    private final HashMap<String, JwtService.OtpExpirationMapping> otpMapping = new HashMap<>();
    private final BorrowItemService borrowItemService;

    public UserService(UserRepository userRepository, UserMapper userMapper, RoleMapper roleMapper, JwtService jwtService, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, CustomUserDetailsService userDetailsService, @Lazy BorrowItemService borrowItemService) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.borrowItemService = borrowItemService;
    }

    private UserNotFoundException getEmailNotFoundResponse(String email) {
        return new UserNotFoundException("User with email '" + email + "' does not exist");
    }

    public List<UserDTO> findAllUsers() {
        return userMapper.toDTOList(userRepository.findAll());
    }

    public UserDTO findUserById(Integer id) {
        if (id == null) {
            throw new UserNotFoundException("User id not given");
        }
        return userMapper.toDTO(userRepository.findById(id).
                orElseThrow(() -> new UserNotFoundException(id)));
    }

    public UserDTO findUserByEmail(String email) {
        if (email == null) {
            throw new UserNotFoundException("Email not given");
        }
        return userMapper.toDTO(userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> getEmailNotFoundResponse(email)));
    }

    public List<UserDTO> findUsersByRoleId(Integer roleId) {
        Role role;
        if (roleId == null) {
            throw new RoleNotFoundException("Role not given");
        }
        try {
            role = Role.fromValue(roleId);
        } catch (IllegalArgumentException e) {
            throw new RoleNotFoundException(roleId);
        }
        return userMapper.toDTOList(userRepository.findByRole(role));
    }

    @Transactional
    public UserDTO updateUserRole(RoleDTO roleDTO, Integer id) {
        UserDTO userDTO = findUserById(id);

        // user to change is an admin, and their new role is not an admin
        // this is only possible if another user is an admin
        if (userDTO.getRole().equals(Role.ADMIN) && !roleDTO.getId().equals(Role.ADMIN.getId()) && !canRemoveAdmin()) {
            throw new UserAlreadyExistsException("You are the last remaining admin, there should be at least one admin");
        }

        User user = userRepository.findById(id).
                orElseThrow(() -> new UserNotFoundException(id));

        user.setRole(roleMapper.toEntity(roleDTO));
        return userMapper.toDTO(userRepository.save(user));
    }

    @Transactional
    public UserDTO updatePassword(String email, String newPassword) {
        if (newPassword.length() < 8) {
            throw new InvalidCredentialsException("Invalid password, a password should be at least 8 characters long");
        }
        return userRepository.findByEmail(email)
                .map(user -> {
                    user.setPassword(hashPassword(newPassword));
                    return userMapper.toDTO(userRepository.save(user));
                })
                .orElseThrow(() -> getEmailNotFoundResponse(email));
    }

    @Transactional
    public String generateForgotPasswordToken(String email) {
        // check if user exists with the given email
        if (!userRepository.existsByEmail(email)) {
            throw getEmailNotFoundResponse(email);
        }
        return jwtService.generateResetPasswordToken(email);
    }

    @Transactional
    public ResponseEntity<LoginResponse> checkUserLogin(UserLoginDTO userLoginDTO) {
        UserDTO user = this.findUserByEmail(userLoginDTO.getEmail());
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(userLoginDTO.getEmail(), userLoginDTO.getPassword()));
            return this.generateLoginToken(user, authentication);
        } catch (AuthenticationException e) {
            throw new JwtTokenException("Invalid credentials");
        }
    }

    private ResponseEntity<LoginResponse> generateLoginToken(UserDTO userDTO, Authentication authentication) {
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtService.generateToken(userDTO.getEmail());
        return ResponseEntity.ok(new LoginResponse(userDTO, token));
    }

    @Transactional
    public Integer getOneTimePassword(String email) {
        // check if user exists with the given email
        if (!userRepository.existsByEmail(email)) {
            throw getEmailNotFoundResponse(email);
        }
        // remove any existing otp requests by this user
        otpMapping.remove(email);

        JwtService.OtpExpirationMapping otpExpirationMapping = jwtService.generateOneTimePassword();
        otpMapping.put(email, otpExpirationMapping);

        return otpExpirationMapping.otp();
    }

    @Transactional
    public ResponseEntity<LoginResponse> checkOneTimePassword(UserLoginDTO userLoginDTO) {
        String email = userLoginDTO.getEmail();
        String password = userLoginDTO.getPassword();
        // check if user exists with the given email
        if (!userRepository.existsByEmail(email)) {
            throw getEmailNotFoundResponse(email);
        }
        // check if the user has requested a one time password
        if (!otpMapping.containsKey(email)) {
            System.err.println("One time password is not requested");
            throw new OneTimePasswordException();
        }
        // check if the entered password is a number, so it can be parsed to an Integer
        if (!StringUtils.isNumeric(password)) {
            System.err.println("One time password should be a number");
            throw new OneTimePasswordException();
        }

        JwtService.OtpExpirationMapping otpExpirationMapping = otpMapping.get(email);
        // check if the entered password is correct
        if (!otpExpirationMapping.otp().equals(Integer.parseInt(password))) {
            System.err.println("One time password is incorrect");
            throw new OneTimePasswordException();
        }
        // check if the entered password is still valid, it hasn't expired yet
        if (!jwtService.validateOneTimePassword(otpExpirationMapping)) {
            System.err.println("One time password has expired");
            throw new OneTimePasswordException();
        }

        // valid otp, the user can log in
        otpMapping.remove(email);
        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
        UsernamePasswordAuthenticationToken otpAuthorizationToken =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        return this.generateLoginToken(this.findUserByEmail(email), otpAuthorizationToken);
    }

    public void clearUserContext(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        request.getSession().invalidate();
    }

    @Transactional
    public UserDTO createNewUser(UserSignupDTO userSignupDTO) {
        if (userSignupDTO.getFirstName() == null || userSignupDTO.getLastName() == null ||
                userSignupDTO.getEmail() == null || userSignupDTO.getPassword() == null ||
                userSignupDTO.getUniversityId() == null) {
            throw new InvalidCredentialsException("Invalid credentials, no input field is optional");
        }

        String email = userSignupDTO.getEmail().toLowerCase();
        // check if email is a UT email address
        if (!email.endsWith("@student.utwente.nl") && !email.endsWith("@utwente.nl")) {
            throw new InvalidCredentialsException("Invalid email address, should be an existing UT email");
        }
        // check if there already exists a user with that email
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("User with email '" + email + "' does already exist");
        }

        String universityId = userSignupDTO.getUniversityId().toLowerCase();
        // check if the universityId start with s or m
        if (!universityId.startsWith("s") && !universityId.startsWith("m")) {
            universityId = email.endsWith("@student.utwente.nl") ? 's' + universityId : 'm' + universityId;
        }
        // check if after the s or m, the universityId is followed by a number
        if (!StringUtils.isNumeric(universityId.substring(1))) {
            throw new InvalidCredentialsException("Invalid university ID, should be 's' or 'm' followed by a number");
        }

        String password = userSignupDTO.getPassword();
        if (password.length() < 8) {
            throw new InvalidCredentialsException("Invalid password, a password should be at least 8 characters long");
        }

        // set lowercased email and possibly altered universityId and hashed password in the user DTO
        userSignupDTO.setEmail(email);
        userSignupDTO.setUniversityId(universityId);
        userSignupDTO.setPassword(hashPassword(userSignupDTO.getPassword()));

        User user = userMapper.toEntity(userSignupDTO);

        // the first user in the system will be an admin
        if (findAllUsers().isEmpty()) {
            user.setRole(Role.ADMIN);
        }

        return userMapper.toDTO(userRepository.save(user));
    }

    private String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }


    @Transactional
    public Integer getUserIdFromSession() {
        try {
            CustomUserDetails user = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            return this.findUserByEmail(user.getUsername()).getId();
        } catch (Exception e) {
            // in case anything unexpected happens(e.g. the securityContext is not set) return an unauthorized exception
            throw new JwtTokenException();
        }
    }

    @Transactional
    public void deleteUser(Integer userId) {
        UserDTO user = findUserById(userId);
        if (user.getRole().equals(Role.ADMIN) && !canRemoveAdmin())  {
            throw new UserAlreadyExistsException("You are the last remaining admin, theres should be at least one admin");
        }

        // return all items the user has borrowed
        List<BorrowItemDTO> borrowedItems = borrowItemService.getBorrowedItemsByUser(userId, false);
        borrowItemService.returnBorrowedItems(userId, borrowedItems);

        userRepository.delete(userMapper.toEntity(user));
    }

    /**
     * Check if it is safe to remove an admin from the system
     * @return if an admin can be removed
     */
    private boolean canRemoveAdmin() {
        return findUsersByRoleId(Role.ADMIN.getValue()).size() > 1;
    }

    @Transactional
    public void deleteAll() {
        userRepository.deleteAll();
    }

    public record LoginResponse(UserDTO user, String token) {
    }

}
