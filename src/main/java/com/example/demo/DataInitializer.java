package com.example.demo;

import com.example.demo.entity.Department;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.Patient;
import com.example.demo.entity.Role;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final PatientRepository patientRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(DoctorRepository doctorRepository,
                           DepartmentRepository departmentRepository,
                           PatientRepository patientRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.patientRepository = patientRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // ---- Seed Doctors ----
        doctorRepository.deleteAll();
        departmentRepository.deleteAll();

        Department d1 = new Department("Khoa Tim Mạch");
        Department d2 = new Department("Khoa Thần Kinh");
        Department d3 = new Department("Khoa Nhi");
        departmentRepository.saveAll(List.of(d1, d2, d3));

        String[] names = {
            "BS. Nguyễn Văn An", "BS. Trần Thị Bình", "BS. Lê Hoàng Cường",
            "BS. Phạm Thị Dung", "Dr. Meredith Grey", "BS. Vũ Trọng Phụng",
            "BS. Đặng Văn Hải", "Dr. Gregory House", "BS. Đỗ Quốc Anh",
            "BS. Ngô Thị Yến", "Dr. Stephen Strange", "BS. Lý Bảo Lộc",
            "BS. Đinh Thu Thủy", "BS. Trịnh Ngọc Nam", "Dr. Shaun Murphy"
        };
        String[] avatars = {
            "https://randomuser.me/api/portraits/men/32.jpg", "https://randomuser.me/api/portraits/women/44.jpg", "https://randomuser.me/api/portraits/men/46.jpg",
            "https://randomuser.me/api/portraits/women/68.jpg", "https://randomuser.me/api/portraits/women/65.jpg", "https://randomuser.me/api/portraits/men/22.jpg",
            "https://randomuser.me/api/portraits/men/25.jpg", "https://randomuser.me/api/portraits/men/33.jpg", "https://randomuser.me/api/portraits/men/60.jpg",
            "https://randomuser.me/api/portraits/women/90.jpg", "https://randomuser.me/api/portraits/men/44.jpg", "https://randomuser.me/api/portraits/men/82.jpg",
            "https://randomuser.me/api/portraits/women/12.jpg", "https://randomuser.me/api/portraits/men/11.jpg", "https://randomuser.me/api/portraits/men/91.jpg"
        };

        List<Doctor> doctors = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            Doctor doctor = new Doctor();
            doctor.setName(names[i]);
            doctor.setImage(avatars[i]);
            if (i < 5) { doctor.setSpecialty("Chuyên gia Tim Mạch"); doctor.setDepartment(d1); }
            else if (i < 10) { doctor.setSpecialty("Chuyên gia Thần Kinh"); doctor.setDepartment(d2); }
            else { doctor.setSpecialty("Chuyên gia Nhi Khoa"); doctor.setDepartment(d3); }
            doctors.add(doctor);
        }
        doctorRepository.saveAll(doctors);

        // ---- Seed Test Users ----
        // Xoá cũ, tạo lại để đảm bảo password được BCrypt đúng
        patientRepository.deleteAll();
        roleRepository.deleteAll();

        // Flush and save fresh Role entities
        Role patientRole = new Role("PATIENT");
        Role adminRole   = new Role("ADMIN");
        patientRole = roleRepository.saveAndFlush(patientRole);
        adminRole   = roleRepository.saveAndFlush(adminRole);

        Patient user = new Patient("user", passwordEncoder.encode("123456"), "user@clinic.com");
        user.getRoles().add(patientRole);
        patientRepository.save(user);

        Patient admin = new Patient("admin", passwordEncoder.encode("123456"), "admin@clinic.com");
        admin.getRoles().add(adminRole);
        patientRepository.save(admin);

        System.out.println("✅ Seeded 15 doctors + 2 test accounts (user/admin, password: 123456)");
    }
}
