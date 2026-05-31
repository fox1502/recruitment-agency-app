package com.fox.model;

import com.fox.enums.Role;

public class Recruiter {

    private Long recruiterId;
    private String companyName;
    private String companyWebsite;
    private String location;
    private String bio;
    private String companyDescription;

    // Дані користувача
    private String firstname;
    private String lastname;
    private String email;
    private String phone;
    private String photoPath;
    private String password; // ← ДОДАНО
    private Role role;

    // Порожній конструктор
    public Recruiter() {
    }

    // Повний конструктор
    public Recruiter(
          Long recruiterId,
          String companyName,
          String companyWebsite,
          String location,
          String bio,
          String companyDescription,
          String firstname,
          String lastname,
          String email,
          String phone,
          String photoPath,
          String password,
          Role role
    ) {
        this.recruiterId = recruiterId;
        this.companyName = companyName;
        this.companyWebsite = companyWebsite;
        this.location = location;
        this.bio = bio;
        this.companyDescription = companyDescription;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.phone = phone;
        this.photoPath = photoPath;
        this.password = password;
        this.role = role;
    }

    // =========================
    // GETTERS / SETTERS
    // =========================

    public Long getRecruiterId() {
        return recruiterId;
    }

    public void setRecruiterId(Long recruiterId) {
        this.recruiterId = recruiterId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyWebsite() {
        return companyWebsite;
    }

    public void setCompanyWebsite(String companyWebsite) {
        this.companyWebsite = companyWebsite;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCompanyDescription() {
        return companyDescription;
    }

    public void setCompanyDescription(String companyDescription) {
        this.companyDescription = companyDescription;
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

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    // PASSWORD
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // ROLE
    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}