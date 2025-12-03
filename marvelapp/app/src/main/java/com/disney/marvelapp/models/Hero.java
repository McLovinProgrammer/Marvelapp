package com.disney.marvelapp.models;

public class Hero {
    private String id;
    private String name;
    private String fullName;
    private String intelligence;
    private String strength;
    private String speed;
    private String durability;
    private String power;
    private String combat;
    private String placeOfBirth;
    private String firstAppearance;
    private String publisher;
    private String occupation;
    private String base;
    private String groupAffiliation;
    private String imageUrl;
    private String description;

    public Hero() {
    }

    public Hero(String id, String name, String fullName, String imageUrl) {
        this.id = id;
        this.name = name;
        this.fullName = fullName;
        this.imageUrl = imageUrl;
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getIntelligence() {
        return intelligence;
    }

    public void setIntelligence(String intelligence) {
        this.intelligence = intelligence;
    }

    public String getStrength() {
        return strength;
    }

    public void setStrength(String strength) {
        this.strength = strength;
    }

    public String getSpeed() {
        return speed;
    }

    public void setSpeed(String speed) {
        this.speed = speed;
    }

    public String getDurability() {
        return durability;
    }

    public void setDurability(String durability) {
        this.durability = durability;
    }

    public String getPower() {
        return power;
    }

    public void setPower(String power) {
        this.power = power;
    }

    public String getCombat() {
        return combat;
    }

    public void setCombat(String combat) {
        this.combat = combat;
    }

    public String getPlaceOfBirth() {
        return placeOfBirth;
    }

    public void setPlaceOfBirth(String placeOfBirth) {
        this.placeOfBirth = placeOfBirth;
    }

    public String getFirstAppearance() {
        return firstAppearance;
    }

    public void setFirstAppearance(String firstAppearance) {
        this.firstAppearance = firstAppearance;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public String getBase() {
        return base;
    }

    public void setBase(String base) {
        this.base = base;
    }

    public String getGroupAffiliation() {
        return groupAffiliation;
    }

    public void setGroupAffiliation(String groupAffiliation) {
        this.groupAffiliation = groupAffiliation;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGeneratedDescription() {
        if (description != null && !description.isEmpty()) {
            return description;
        }

        StringBuilder desc = new StringBuilder();
        if (fullName != null && !fullName.isEmpty() && !fullName.equals("-") && !fullName.equals("null")) {
            desc.append("Nombre completo: ").append(fullName).append(". ");
        }
        if (publisher != null && !publisher.isEmpty() && !publisher.equals("null")) {
            desc.append("Editorial: ").append(publisher).append(". ");
        }
        if (occupation != null && !occupation.isEmpty() && !occupation.equals("-") && !occupation.equals("null")) {
            desc.append("Ocupación: ").append(occupation).append(".");
        }

        return desc.length() > 0 ? desc.toString() : "Superhéroe legendario con habilidades extraordinarias";
    }

    public int getTotalPower() {
        int total = 0;
        try {
            total += Integer.parseInt(intelligence != null ? intelligence : "0");
            total += Integer.parseInt(strength != null ? strength : "0");
            total += Integer.parseInt(speed != null ? speed : "0");
            total += Integer.parseInt(durability != null ? durability : "0");
            total += Integer.parseInt(power != null ? power : "0");
            total += Integer.parseInt(combat != null ? combat : "0");
        } catch (NumberFormatException e) {
            total = 300;
        }
        return total;
    }
}