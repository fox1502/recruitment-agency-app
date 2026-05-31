package com.fox.model;

import java.util.Objects;

public class Skill {

    private Integer skillId;
    private String name;

    // Порожній конструктор
    public Skill() {
    }

    // Конструктор з параметрами (змінено на Integer)
    public Skill(Integer skillId, String name) {
        this.skillId = skillId;
        this.name = name;
    }

    // Геттер повертає Integer (може бути null)
    public Integer getSkillId() {
        return skillId;
    }

    // Сеттер приймає Integer
    public void setSkillId(Integer skillId) {
        this.skillId = skillId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name != null ? name : "";
    }

    // Безпечний equals, що враховує null
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Skill skill = (Skill) o;
        return Objects.equals(skillId, skill.skillId);
    }

    // Безпечний hashCode, що враховує null
    @Override
    public int hashCode() {
        return Objects.hashCode(skillId);
    }
}