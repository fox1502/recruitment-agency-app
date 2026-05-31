package com.fox.model;

import com.fox.enums.Role;
import java.time.LocalDate;

public class Candidate {

    private Long id;
    private String firstname;
    private String lastname;
    private String email;
    private String phone;
    private String password;
    private Role role;
    private String photoPath;       // Шлях до файлу зображення (може бути null)
    private LocalDate interviewDate;// Змінено з Role на String

    public Candidate() {
    }

    // Конструктор, який використовує CandidateRepository
    public Candidate(
          Long id,
          String firstname,
          String lastname,
          String email,
          String phone,
          String password,
          Role role,
          String photoPath,
          LocalDate interviewDate

    ) {
        this.id = id;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.role = role;
        this.photoPath = photoPath;
        this.interviewDate = interviewDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;

    }
    public void setRole(Role role) {
    this.role = role;}

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }

    public LocalDate getInterviewDate() { return interviewDate; }
    public void setInterviewDate(LocalDate interviewDate) { this.interviewDate = interviewDate; }

    // Метод для коректного відображення у ListView
    @Override
    public String toString() {
        return lastname + " " + firstname;
    }
}

