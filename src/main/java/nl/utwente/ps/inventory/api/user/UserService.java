package nl.utwente.ps.inventory.api.user;

import jakarta.servlet.http.HttpServletRequest;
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

@Service
public class UserService {

    private final BorrowItemService borrowItemService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    // <email, <token, expireDate>>
    private final HashMap<String, JwtService.OtpExpirationMapping> otpMapping = new HashMap<>();

    public UserService(BorrowItemService borrowItemService, UserRepository userRepository, UserMapper userMapper, RoleMapper roleMapper, JwtService jwtService, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, CustomUserDetailsService userDetailsService) {
        this.borrowItemService = borrowItemService;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    private UserNotFoundException getEmailNotFoundResponse(String email) {
        return new UserNotFoundException("User with email '" + email + "' does not exist");
    }

    @Transactional
    public List<UserDTO> findAllUsers() {
        return userMapper.toDTOList(userRepository.findAll());
    }

    @Transactional
    public UserDTO findUserById(Integer id) {
        return userMapper.toDTO(userRepository.findById(id).
                orElseThrow(() -> new UserNotFoundException(id)));
    }

    @Transactional
    public UserDTO findUserByEmail(String email)
    {
        return this.getUserByEmail(email);
    }

    private UserDTO getUserByEmail(String email) {
        if (email == null) {
            throw new UserNotFoundException("Email not given");
        }
        return userMapper.toDTO(userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> getEmailNotFoundResponse(email)));
    }

    @Transactional
    public List<UserDTO> findUsersWithBorrowItems() {
        // Fetch all users
        List<User> allUsers = userRepository.findAll();

        // Filter users who have borrowed items using BorrowItemService
        List<User> usersWithBorrowItems = allUsers.stream()
                .filter(user -> !borrowItemService.getAllBorrowItemsByUserId(user.getId()).isEmpty())
                .toList();

        // Map the filtered users to DTOs
        return userMapper.toDTOList(usersWithBorrowItems);
    }

    @Transactional
    public List<UserDTO> findUsersByRoleId(Integer roleId) {
        Role role;
        try {
            role = Role.fromValue(roleId);
        } catch (IllegalArgumentException e) {
            throw new RoleNotFoundException(roleId);
        }
        return userMapper.toDTOList(userRepository.findByRole(role));
    }

    @Transactional
    public UserDTO updateUserRole(RoleDTO roleDTO, Integer id) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setRole(roleMapper.toEntity(roleDTO));
                    return userMapper.toDTO(userRepository.save(user));
                })
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional
    public UserDTO updatePassword(String email, String newPassword) {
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
        return this.validateUserByCredentials(userLoginDTO, false);
    }

    private ResponseEntity<LoginResponse> validateUserByCredentials(UserLoginDTO userLoginDTO, boolean usedOtp) {
        UserDTO user = this.getUserByEmail(userLoginDTO.getEmail());
        String token = usedOtp? this.generateOtpLoginToken(userLoginDTO.getEmail()) : this.generateLoginToken(userLoginDTO);
        return ResponseEntity.ok(new LoginResponse(user, token));
    }


        private String generateLoginToken(UserLoginDTO userLoginDTO) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(userLoginDTO.getEmail(), userLoginDTO.getPassword()));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (AuthenticationException e) {
            throw new JwtTokenException("Invalid credentials");
        }
        return jwtService.generateToken(userLoginDTO.getEmail());
    }

    private String generateOtpLoginToken(String email) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(email);

        UsernamePasswordAuthenticationToken otpAuthToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        otpAuthToken.setAuthenticated(true);

        return jwtService.generateToken(email);
    }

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
        UserLoginDTO user = userMapper.toLoginDTO(userRepository.findByEmail(email)
                .orElseThrow(() -> getEmailNotFoundResponse(email)));
        return this.validateUserByCredentials(user, true);
    }

    public void clearUserContext(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        request.getSession().invalidate();
    }

    @Transactional
    public UserDTO createNewUser(UserSignupDTO userSignupDTO) {
        String email = userSignupDTO.getEmail().toLowerCase();
        // check if email is a UT email address
        if (!email.endsWith("@student.utwente.nl") && !email.endsWith("@utwente.nl")) {
            throw new UserNotFoundException("Invalid email address, should be an existing UT email");
        }
        // check if there already exists a user with that email
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException(email);
        }

        String universityId = userSignupDTO.getUniversityId().toLowerCase();
        // check if the universityId start with s or m
        if (!universityId.startsWith("s") && !universityId.startsWith("m")) {
            universityId = email.endsWith("@student.utwente.nl")? 's'+universityId : 'm'+universityId;
        }
        // check if after the s or m, the universityId is followed by a number
        if (!StringUtils.isNumeric(universityId.substring(1))) {
            throw new UserNotFoundException("Invalid university ID, should be 's' or 'm' followed by a number");
        }

        // set lowercased email and possibly altered universityId and hashed password in the user DTO
        userSignupDTO.setEmail(email);
        userSignupDTO.setUniversityId(universityId);
        userSignupDTO.setPassword(hashPassword(userSignupDTO.getPassword()));

        return userMapper.toDTO(userRepository.save(userMapper.toEntity(userSignupDTO)));
    }

    private String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }


    @Transactional
    public Integer getUserIdFromSession() {
        CustomUserDetails user = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return this.getUserByEmail(user.getUsername()).getId();
    }

    public record LoginResponse(UserDTO user, String token) { }

}
