package com.fox.config;

public class VacancyResponseInfo {
    private final int responseId;      // ID запису у таблиці vacancy_responses
    private final int vacancyId;       // Щоб знати, яку саме вакансію відкрити, якщо треба
    private final String vacancyTitle; // Назва вакансії (для відображення)
    private final int candidateId;     // Щоб відкрити профіль кандидата
    private final String candidateName;// ПІБ кандидата (для відображення)
    private final String status;       // Поточний статус (PENDING, ACCEPTED, REJECTED)

    public VacancyResponseInfo(int responseId, int vacancyId, String vacancyTitle,
          int candidateId, String candidateName, String status) {
        this.responseId = responseId;
        this.vacancyId = vacancyId;
        this.vacancyTitle = vacancyTitle;
        this.candidateId = candidateId;
        this.candidateName = candidateName;
        this.status = status;
    }

    // Геттери (обов'язково для PropertyValueFactory у JavaFX)
    public int getResponseId() { return responseId; }
    public int getVacancyId() { return vacancyId; }
    public String getVacancyTitle() { return vacancyTitle; }
    public int getCandidateId() { return candidateId; }
    public String getCandidateName() { return candidateName; }
    public String getStatus() { return status; }
}