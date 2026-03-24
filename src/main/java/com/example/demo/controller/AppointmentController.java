package com.example.demo.controller;

import com.example.demo.entity.Appointment;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.Patient;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/enroll")
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Autowired
    public AppointmentController(AppointmentRepository appointmentRepository,
                                 DoctorRepository doctorRepository,
                                 PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    // GET: Show booking form
    @GetMapping("/appointment/{doctorId}")
    public String showBookingForm(@PathVariable Long doctorId, Model model) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found: " + doctorId));
        model.addAttribute("doctor", doctor);
        model.addAttribute("appointment", new Appointment());
        return "enroll/appointment-form";
    }

    // POST: Save appointment
    @PostMapping("/save")
    public String saveAppointment(@ModelAttribute Appointment appointment,
                                  @RequestParam Long doctorId,
                                  Principal principal) {
        // Get currently logged-in patient from DB using Principal
        String username = principal.getName();
        Patient patient = patientRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Patient not found: " + username));

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found: " + doctorId));

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointmentRepository.save(appointment);

        return "redirect:/enroll/my-appointments";
    }

    // GET: List my appointments
    @GetMapping("/my-appointments")
    public String myAppointments(Principal principal, Model model) {
        String username = principal.getName();
        List<Appointment> appointments = appointmentRepository.findByPatientUsername(username);
        model.addAttribute("appointments", appointments);
        return "enroll/my-appointments";
    }
}
