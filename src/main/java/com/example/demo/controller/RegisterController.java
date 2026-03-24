package com.example.demo.controller;

import com.example.demo.entity.Patient;
import com.example.demo.entity.Role;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.security.crypto.password.PasswordEncoder;

@Controller
@RequestMapping("/register")
public class RegisterController {

    private final PatientRepository patientRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public RegisterController(PatientRepository patientRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.patientRepository = patientRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String showRegistrationForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "register";
    }

    @PostMapping
    public String processRegistration(@ModelAttribute("patient") Patient patient, RedirectAttributes redirectAttributes) {
        
        // Fetch the role 'PATIENT' from the database. 
        // If it does not exist, create and save it first.
        Role patientRole = roleRepository.findByName("PATIENT")
                .orElseGet(() -> {
                    Role newRole = new Role("PATIENT");
                    return roleRepository.save(newRole);
                });
        
        // Assign this 'PATIENT' role to the user by default
        patient.addRole(patientRole);
        
        // Hash the password since we use BCrypt now
        patient.setPassword(passwordEncoder.encode(patient.getPassword()));
        
        // Save the patient
        patientRepository.save(patient);
        
        redirectAttributes.addFlashAttribute("successMessage", "Registration exacted successfully. You can now login!");
        return "redirect:/login";
    }
}
