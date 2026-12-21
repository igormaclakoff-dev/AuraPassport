package ru.auracode.aurapassport.model;

public class WizardSession {
    public enum Step {
        NAME,
        AGE,
        GENDER,
        SUMMARY
    }

    private Step step = Step.NAME;
    private String fullName;
    private int age;
    private String gender;

    public Step getStep() {
        return this.step;
    }

    public void setStep(Step step) {
        this.step = step;
    }

    public String getFullName() {
        return this.fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public int getAge() {
        return this.age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return this.gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }
}
