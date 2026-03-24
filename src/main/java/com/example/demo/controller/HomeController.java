package com.example.demo.controller;

import com.example.demo.entity.Doctor;
import com.example.demo.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    private final DoctorRepository doctorRepository;

    @Autowired
    public HomeController(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @GetMapping({"/", "/home"})
    public String home(@RequestParam(defaultValue = "0") int page, Model model) {
        int pageSize = 5;
        Page<Doctor> doctorPage = doctorRepository.findAll(PageRequest.of(page, pageSize));

        model.addAttribute("doctorPage", doctorPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", doctorPage.getTotalPages());

        return "home";
    }

    // Ajax search endpoint — returns JSON list of matched doctors
    @GetMapping("/api/doctors/search")
    @ResponseBody
    public List<Map<String, Object>> searchDoctors(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "0") int page) {

        Page<Doctor> result = doctorRepository.findByNameContainingIgnoreCase(
                name, PageRequest.of(page, 5));

        return result.getContent().stream().map(d -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", d.getId());
            map.put("name", d.getName());
            map.put("image", d.getImage() != null ? d.getImage() : "");
            map.put("specialty", d.getSpecialty() != null ? d.getSpecialty() : "");
            map.put("department", d.getDepartment() != null ? d.getDepartment().getName() : "N/A");
            return map;
        }).collect(Collectors.toList());
    }
}
