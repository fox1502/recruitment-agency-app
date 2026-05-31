package com.fox.model;

import java.util.ArrayList;
import java.util.List;

public class Resume {

    private Long id;
    private Long candidateId;
    private String summary;
    private String experience;
    private String education;

    // 🚀 ВИПРАВЛЕНО: Тепер зберігаємо список ID навичок замість одного ідентифікатора
    private List<Integer> skillIds = new ArrayList<>();

    // Текстові поля для посилань на соцмережі
    private String instagram;
    private String telegram;
    private String discord;
    private String github;
    private String linkedin;

    // Пустий конструктор
    public Resume() {
    }

    // Повний конструктор
    public Resume(
          Long id,
          Long candidateId,
          String summary,
          String experience,
          String education,
          List<Integer> skillIds, // 🚀 ВИПРАВЛЕНО: приймаємо список списком
          String instagram,
          String telegram,
          String discord,
          String github,
          String linkedin
    ) {
        this.id = id;
        this.candidateId = candidateId;
        this.summary = summary;
        this.experience = experience;
        this.education = education;
        this.skillIds = skillIds != null ? skillIds : new ArrayList<>(); // Захист від NullPointerException
        this.instagram = instagram;
        this.telegram = telegram;
        this.discord = discord;
        this.github = github;
        this.linkedin = linkedin;
    }

    /**
     * Повертає короткий опис об'єкта резюме для логування чи діагностики.
     */
    public String getBriefDescription() {
        return String.format(
              "Резюме #%d (Кандидат ID: %d) | Досвід: %s | ID Навичок: %s",
              id,
              candidateId,
              (experience != null && !experience.isEmpty() ? experience : "не вказано"),
              (skillIds != null && !skillIds.isEmpty() ? skillIds.toString() : "не вказано") // 🚀 ВИПРАВЛЕНО: виводить весь список [1, 2, 5]
        );
    }

    // Геттери та Сеттери для базових полів
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public Long getCandidateId() {
        return candidateId;
    }
    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
    }

    public String getSummary() {
        return summary;
    }
    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getExperience() {
        return experience;
    }
    public void setExperience(String experience) {
        this.experience = experience;
    }
    public String getEducation() {
        return education;
    }
    public void setEducation(String education) {
        this.education = education;
    }

    // 🚀 ВИПРАВЛЕНО: Геттер та сеттер тепер працюють зі списком List<Integer>
    public List<Integer> getSkillIds() {
        return skillIds;
    }
    public void setSkillIds(List<Integer> skillIds) {
        this.skillIds = skillIds != null ? skillIds : new ArrayList<>();
    }

    // Геттери та Сеттери для соціальних мереж
    public String getInstagram() {
        return instagram;
    }
    public void setInstagram(String instagram) {
        this.instagram = instagram;
    }

    public String getTelegram() {
        return telegram;
    }
    public void setTelegram(String telegram) {
        this.telegram = telegram;
    }

    public String getDiscord() {
        return discord;
    }
    public void setDiscord(String discord) {
        this.discord = discord;
    }

    public String getGithub() {
        return github;
    }
    public void setGithub(String github) {
        this.github = github;
    }

    public String getLinkedin() {
        return linkedin;
    }
    public void setLinkedin(String linkedin) {
        this.linkedin = linkedin;
    }
}