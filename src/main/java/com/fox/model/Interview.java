package com.fox.model;


import java.time.LocalDateTime;

public class Interview {
    private int id;
    private long candidateId;
    private int vacancyId;
    private LocalDateTime interviewDate;
    private String status;

    public Interview() {}

    public Interview(long candidateId, int vacancyId, LocalDateTime interviewDate, String status) {
        this.candidateId = candidateId;
        this.vacancyId = vacancyId;
        this.interviewDate = interviewDate;
        this.status = status;
    }

    // Геттери та Сеттери
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public long getCandidateId() { return candidateId; }
    public void setCandidateId(long candidateId) { this.candidateId = candidateId; }

    public int getVacancyId() { return vacancyId; }
    public void setVacancyId(int vacancyId) { this.vacancyId = vacancyId; }

    public LocalDateTime getInterviewDate() { return interviewDate; }
    public void setInterviewDate(LocalDateTime interviewDate) { this.interviewDate = interviewDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}