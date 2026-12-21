package ru.auracode.aurapassport.model;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Passport {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy")
            .withZone(ZoneId.systemDefault());

    private final UUID uuid;
    private String ownerName;
    private final String number;
    private String fullName;
    private int age;
    private String gender;
    private long issuedAt;
    private final Map<String, String> docNumbers = new HashMap<>();
    private final Map<String, Long> docIssued = new HashMap<>();
    private final Map<String, String> docRanks = new HashMap<>();
    private final Map<String, String> docPositions = new HashMap<>();

    public Passport(UUID uuid, String ownerName, String number, String fullName, int age, String gender, long issuedAt) {
        this.uuid = uuid;
        this.ownerName = ownerName;
        this.number = number;
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.issuedAt = issuedAt;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public String getOwnerName() {
        return this.ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getNumber() {
        return this.number;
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

    public long getIssuedAt() {
        return this.issuedAt;
    }

    public void setIssuedAt(long issuedAt) {
        this.issuedAt = issuedAt;
    }

    public String getIssuedDate() {
        return DATE_FORMAT.format(Instant.ofEpochMilli(this.issuedAt));
    }

    public Map<String, String> getDocNumbers() {
        return this.docNumbers;
    }

    public Map<String, Long> getDocIssued() {
        return this.docIssued;
    }

    public String getDocNumber(String id) {
        return this.docNumbers.get(id);
    }

    public long getDocIssuedAt(String id) {
        Long value = this.docIssued.get(id);
        return value != null ? value : this.issuedAt;
    }

    public String getDocDate(String id) {
        return DATE_FORMAT.format(Instant.ofEpochMilli(this.getDocIssuedAt(id)));
    }

    public void setDoc(String id, String number, long issued) {
        this.docNumbers.put(id, number);
        this.docIssued.put(id, issued);
    }

    public Map<String, String> getDocRanks() {
        return this.docRanks;
    }

    public Map<String, String> getDocPositions() {
        return this.docPositions;
    }

    public String getDocRank(String id) {
        return this.docRanks.get(id);
    }

    public String getDocPosition(String id) {
        return this.docPositions.get(id);
    }

    public void setDocRank(String id, String rank) {
        if (rank != null && !rank.isBlank()) {
            this.docRanks.put(id, rank);
        }
    }

    public void setDocPosition(String id, String position) {
        if (position != null && !position.isBlank()) {
            this.docPositions.put(id, position);
        }
    }
}
