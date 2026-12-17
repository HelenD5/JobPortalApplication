package com.jobportalapplication.config;

import com.jobportalapplication.entity.*;
import com.jobportalapplication.repository.CompanyRepository;
import com.jobportalapplication.repository.JobRepository;
import com.jobportalapplication.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.username:admin}")
    private String adminUsername;

    @Value("${admin.email:}")
    private String adminEmail;

    @Value("${admin.password:}")
    private String adminPassword;

    @Value("${app.seed.demo:false}")
    private boolean seedDemoData;

    @Value("${app.seed.demo-recruiter-email:}")
    private String demoRecruiterEmail;

    @Value("${app.seed.demo-recruiter-password:}")
    private String demoRecruiterPassword;

    @Value("${app.seed.demo-applicant-email:}")
    private String demoApplicantEmail;

    @Value("${app.seed.demo-applicant-password:}")
    private String demoApplicantPassword;

    public DataInitializer(UserRepository userRepository,
                           CompanyRepository companyRepository,
                           JobRepository jobRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        seedAdminUser();

        if (seedDemoData) {
            seedDemoCompanyAndRecruiter();
            seedDemoApplicant();
        }
    }

    private void seedAdminUser() {
        if (isBlank(adminEmail) || isBlank(adminPassword)) {
            System.out.println(">>> ADMIN_EMAIL or ADMIN_PASSWORD not configured; skipping admin seeding.");
            return;
        }

        if (userRepository.findByEmail(adminEmail).isEmpty()) {
            User admin = User.builder()
                    .name(isBlank(adminUsername) ? "admin" : adminUsername)
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .role(RoleEnum.ADMIN)
                    .build();
            userRepository.save(admin);
            System.out.println(">>> Admin account seeded successfully: " + adminEmail);
        }
    }

    private void seedDemoCompanyAndRecruiter() {
        if (isBlank(demoRecruiterEmail) || isBlank(demoRecruiterPassword)) {
            System.out.println(">>> DEMO_RECRUITER_EMAIL or DEMO_RECRUITER_PASSWORD not configured; skipping demo recruiter seeding.");
            return;
        }

        if (companyRepository.findByName("TechCorp Solutions").isEmpty()
                && userRepository.findByEmail(demoRecruiterEmail).isEmpty()) {
            Company company = Company.builder()
                    .name("TechCorp Solutions")
                    .email("contact@techcorp.com")
                    .description("Leading innovative software engineering firm.")
                    .website("https://techcorp.example.com")
                    .location("San Francisco, CA")
                    .status(CompanyStatusEnum.ACTIVE)
                    .build();
            company = companyRepository.save(company);

            User recruiter = User.builder()
                    .name("Sarah Recruiter")
                    .email(demoRecruiterEmail)
                    .password(passwordEncoder.encode(demoRecruiterPassword))
                    .role(RoleEnum.RECRUITER)
                    .company(company)
                    .phone("+1 555-0199")
                    .location("San Francisco, CA")
                    .build();
            recruiter = userRepository.save(recruiter);

            Job job1 = Job.builder()
                    .company(company)
                    .createdBy(recruiter)
                    .title("Senior Backend Engineer (Java & Spring Boot)")
                    .description("We are seeking an experienced Java & Spring Boot engineer to join our cloud platform backend team.")
                    .requiredSkills("Java, Spring Boot, MySQL, REST API, Docker")
                    .location("Remote / San Francisco")
                    .experience("3-5 Years")
                    .salary("$120,000 - $150,000")
                    .employmentType(EmploymentTypeEnum.FULL_TIME)
                    .deadline(LocalDate.now().plusDays(30))
                    .status(JobStatusEnum.PUBLISHED)
                    .build();

            Job job2 = Job.builder()
                    .company(company)
                    .createdBy(recruiter)
                    .title("Full Stack Web Developer (Java + React)")
                    .description("Build modern web interfaces with React and Java Spring Boot backend services.")
                    .requiredSkills("Java, Spring Boot, MySQL, React, JavaScript, CSS")
                    .location("San Francisco, CA")
                    .experience("2-4 Years")
                    .salary("$100,000 - $130,000")
                    .employmentType(EmploymentTypeEnum.FULL_TIME)
                    .deadline(LocalDate.now().plusDays(45))
                    .status(JobStatusEnum.PUBLISHED)
                    .build();

            jobRepository.save(job1);
            jobRepository.save(job2);
            System.out.println(">>> Demo company, recruiter, and jobs seeded successfully.");
        }
    }

    private void seedDemoApplicant() {
        if (isBlank(demoApplicantEmail) || isBlank(demoApplicantPassword)) {
            System.out.println(">>> DEMO_APPLICANT_EMAIL or DEMO_APPLICANT_PASSWORD not configured; skipping demo applicant seeding.");
            return;
        }

        if (userRepository.findByEmail(demoApplicantEmail).isEmpty()) {
            User applicant = User.builder()
                    .name("Alex Applicant")
                    .email(demoApplicantEmail)
                    .password(passwordEncoder.encode(demoApplicantPassword))
                    .role(RoleEnum.APPLICANT)
                    .phone("+1 555-0122")
                    .location("Austin, TX")
                    .skills("Java, Spring Boot, MySQL, React, JavaScript")
                    .education("B.S. in Computer Science - UT Austin")
                    .experience("3 years as Software Developer")
                    .build();
            userRepository.save(applicant);
            System.out.println(">>> Demo applicant seeded successfully.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
