package com.fox.model;

public class Vacancy {
    private int id;
    private String title;
    private String workFormat;
    private String companyInfo;
    private String responsibilities;
    private String requirements;
    // 🚀 НОВЕ ПОЛЕ: Зв'язок із рекрутером (ID з таблиці recruiter)
    private Integer recruiterId;

    // Конструктор за замовчуванням
    public Vacancy() {}

    // Конструктор для зручного створення об'єктів (Базовий)
    public Vacancy(int id, String title, String workFormat, String companyInfo, String responsibilities, String requirements) {
        this.id = id;
        this.title = title;
        this.workFormat = workFormat;
        this.companyInfo = companyInfo;
        this.responsibilities = responsibilities;
        this.requirements = requirements;
    }

    // 🚀 НОВИЙ КОНСТРУКТОР: Включає і ID рекрутера (корисно для вибірок з БД)
    public Vacancy(int id, String title, String workFormat, String companyInfo, String responsibilities, String requirements, Integer recruiterId) {
        this.id = id;
        this.title = title;
        this.workFormat = workFormat;
        this.companyInfo = companyInfo;
        this.responsibilities = responsibilities;
        this.requirements = requirements;
        this.recruiterId = recruiterId;
    }

    // --- Геттери та Сеттери ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getWorkFormat() { return workFormat; }
    public void setWorkFormat(String workFormat) { this.workFormat = workFormat; }

    public String getCompanyInfo() { return companyInfo; }
    public void setCompanyInfo(String companyInfo) { this.companyInfo = companyInfo; }

    public String getResponsibilities() { return responsibilities; }
    public void setResponsibilities(String responsibilities) { this.responsibilities = responsibilities; }

    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }

    // 🚀 Геттер та Сеттер для нового поля
    public Integer getRecruiterId() { return recruiterId; }
    public void setRecruiterId(Integer recruiterId) { this.recruiterId = recruiterId; }

    // Перевизначений метод для коректного відображення, якщо знадобиться стандартний ListView
    @Override
    public String toString() {
        return title;
    }
}