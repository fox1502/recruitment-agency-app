package com.fox.service;

import com.fox.model.Candidate;
import com.fox.model.Recruiter;
import com.fox.model.Resume;
import com.fox.model.Skill;
import com.fox.model.Vacancy;
import com.fox.repository.RecruiterRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class RecruiterService {

    private final RecruiterRepository repository = new RecruiterRepository();

    // Підключаємо ваші сервіси
    private final VacancyService vacancyService = new VacancyService();
    private final CandidateService candidateService = new CandidateService();
    private final ResumeService resumeService = new ResumeService();
    private final SkillService skillService = new SkillService();

    public boolean register(Recruiter recruiter, String email, String phone, String password) {
        recruiter.setEmail(email);
        recruiter.setPhone(phone);
        return repository.register(recruiter, email, phone, password);
    }

    public Recruiter findByEmail(String email, String password) {
        System.out.println("[DEBUG Service] Викликаю репозиторій для email: " + email);
        return repository.findByEmail(email, password);
    }

    /**
     * 🔍 Розумний підбір кандидатів для рекрутера:
     * Аналізує текстові вимоги (requirements) всіх вакансій цього рекрутера,
     * визначає, які глобальні скіли з бази там згадуються, і знаходить кандидатів,
     * у яких в резюме обрано хоча б один із цих скілів.
     */
    public List<Candidate> getCandidatesByRecruiterSkills(Long recruiterId) {
        if (recruiterId == null) {
            return List.of();
        }

        // 1. Отримуємо всі вакансії цього рекрутера
        List<Vacancy> recruiterVacancies = vacancyService.getVacanciesByRecruiter(recruiterId.intValue());
        if (recruiterVacancies == null || recruiterVacancies.isEmpty()) {
            System.out.println("[DEBUG Service] У рекрутера немає створених вакансій.");
            return List.of();
        }

        // 2. Отримуємо абсолютно всі навички з бази даних
        List<Skill> allSkills = new ArrayList<>();
        try {
            allSkills = skillService.getAllSkills();
        } catch (Exception e) {
            System.err.println("Помилка завантаження списку скілів: " + e.getMessage());
        }

        if (allSkills == null || allSkills.isEmpty()) {
            return List.of();
        }

        // 3. З'єднуємо тексти вимог усіх вакансій в один рядок для зручного пошуку підрядків
        String allRequirementsText = recruiterVacancies.stream()
              .map(v -> v.getRequirements() != null ? v.getRequirements().toLowerCase() : "")
              .collect(Collectors.joining(" "));

        // 4. Визначаємо, які саме ID скілів згадуються у вимогах рекрутера
        Set<Integer> matchedSkillIds = allSkills.stream()
              .filter(skill -> skill.getName() != null && !skill.getName().isBlank())
              .filter(skill -> allRequirementsText.contains(skill.getName().trim().toLowerCase()))
              .map(Skill::getSkillId)
              .collect(Collectors.toSet());

        // Якщо у текстах вакансій не виявлено жодного збігу зі словником скілів
        if (matchedSkillIds.isEmpty()) {
            System.out.println("[DEBUG Service] У вимогах вакансій рекрутера не знайдено збігів зі словником навичок.");
            return List.of();
        }

        // 5. Отримуємо всіх кандидатів із заповненими резюме
        List<Candidate> allCandidates = candidateService.getCandidatesWithResume();
        if (allCandidates == null || allCandidates.isEmpty()) {
            return List.of();
        }

        // 6. Фільтруємо кандидатів: залишаємо тих, чий список skillIds перетинається з потрібними
        return allCandidates.stream()
              .filter(candidate -> {
                  Resume resume = resumeService.getByCandidateId(candidate.getId());
                  if (resume == null || resume.getSkillIds() == null || resume.getSkillIds().isEmpty()) {
                      return false;
                  }
                  // Перевіряємо, чи є в резюме хоча б один скіл, який вимагає рекрутер
                  return resume.getSkillIds().stream().anyMatch(matchedSkillIds::contains);
              })
              .collect(Collectors.toList());
    }
}