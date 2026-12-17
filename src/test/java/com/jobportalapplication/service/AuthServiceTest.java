package com.jobportalapplication.service;

import com.jobportalapplication.dto.AuthResponse;
import com.jobportalapplication.dto.RegisterRequest;
import com.jobportalapplication.entity.RoleEnum;
import com.jobportalapplication.entity.User;
import com.jobportalapplication.exception.BadRequestException;
import com.jobportalapplication.repository.CompanyRepository;
import com.jobportalapplication.repository.UserRepository;
import com.jobportalapplication.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService createAuthService(Map<String, User> usersByEmail) {
        UserRepository userRepository = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "existsByEmail" -> usersByEmail.containsKey(args[0]);
                    case "save" -> {
                        User user = (User) args[0];
                        if (user.getId() == null) {
                            user.setId((long) (usersByEmail.size() + 1));
                        }
                        usersByEmail.put(user.getEmail(), user);
                        yield user;
                    }
                    default -> throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                }
        );

        CompanyRepository companyRepository = (CompanyRepository) Proxy.newProxyInstance(
                CompanyRepository.class.getClassLoader(),
                new Class<?>[]{CompanyRepository.class},
                (proxy, method, args) -> {
                    throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                }
        );

        PasswordEncoder passwordEncoder = new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return "hashed:" + rawPassword;
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return ("hashed:" + rawPassword).equals(encodedPassword);
            }
        };

        JwtService jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", "0123456789abcdef0123456789abcdef");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);

        AuthenticationManager authenticationManager = authentication -> authentication;

        return new AuthService(userRepository, companyRepository, passwordEncoder, jwtService, authenticationManager);
    }

    @Test
    void blocksPublicAdminRegistration() {
        AuthService authService = createAuthService(new HashMap<>());

        RegisterRequest request = new RegisterRequest();
        request.setName("Fake Admin");
        request.setEmail("fakeadmin@example.com");
        request.setPassword("secret123");
        request.setRole(RoleEnum.ADMIN);

        assertThrows(BadRequestException.class, () -> authService.register(request));
    }

    @Test
    void registersApplicantAndReturnsJwt() {
        Map<String, User> store = new HashMap<>();
        AuthService authService = createAuthService(store);

        RegisterRequest request = new RegisterRequest();
        request.setName("Alex Applicant");
        request.setEmail("alex@example.com");
        request.setPassword("password123");
        request.setRole(RoleEnum.APPLICANT);
        request.setSkills("Java, Spring Boot");

        AuthResponse response = authService.register(request);

        assertNotNull(response.getToken());
        assertEquals(RoleEnum.APPLICANT, response.getRole());
        assertEquals("alex@example.com", response.getEmail());
        assertEquals("hashed:password123", store.get("alex@example.com").getPassword());
    }
}
