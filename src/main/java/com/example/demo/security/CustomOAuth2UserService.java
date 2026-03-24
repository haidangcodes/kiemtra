package com.example.demo.security;

import com.example.demo.entity.Patient;
import com.example.demo.entity.Role;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.RoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final PatientRepository patientRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomOAuth2UserService(PatientRepository patientRepository,
                                   RoleRepository roleRepository,
                                   PasswordEncoder passwordEncoder) {
        this.patientRepository = patientRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        // Extract info from Google profile
        String email = oAuth2User.getAttribute("email");

        // Use email as username (remove special chars for safe username)
        String username = email.split("@")[0];

        // Auto-register if user doesn't exist
        if (patientRepository.findByUsername(username).isEmpty()) {
            Role patientRole = roleRepository.findByName("PATIENT")
                    .orElseGet(() -> roleRepository.saveAndFlush(new Role("PATIENT")));

            Patient patient = new Patient();
            patient.setUsername(username);
            patient.setEmail(email);
            // Random password since they log in via Google
            patient.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            patient.getRoles().add(patientRole);
            patientRepository.save(patient);

            System.out.println("✅ Auto-registered Google user: " + username + " (" + email + ")");
        }

        return oAuth2User;
    }
}
