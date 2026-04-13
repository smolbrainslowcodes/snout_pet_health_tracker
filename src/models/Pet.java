package models;

import java.util.List;
import java.util.ArrayList;

public class Pet {
    private String name;
    private String dob;
    private String weight;
    private String species;
    private String gender;
    private String breed;
    private String allergies;
    private String medications;
    private String vaccinations;
    private String primaryVetContact;
    private String diet;
    private String identification;
    private String imageUrl;
    private List<String> reminders;

    // A builder-style constructor approach or full constructor depending on use cases.
    // For simplicity, providing a no-args and full-args constructor.
    public Pet() {
        this.reminders = new ArrayList<>();
    }

    public Pet(String name, String dob, String weight, String species, String gender, String breed, 
               String allergies, String medications, String vaccinations, String primaryVetContact, 
               String diet, String identification, String imageUrl, List<String> reminders) {
        this.name = name;
        this.dob = dob;
        this.weight = weight;
        this.species = species;
        this.gender = gender;
        this.breed = breed;
        this.allergies = allergies;
        this.medications = medications;
        this.vaccinations = vaccinations;
        this.primaryVetContact = primaryVetContact;
        this.diet = diet;
        this.identification = identification;
        this.imageUrl = imageUrl;
        this.reminders = reminders != null ? reminders : new ArrayList<>();
    }

    // Getters
    public String getName() { return name; }
    public String getDob() { return dob; }
    public String getWeight() { return weight; }
    public String getSpecies() { return species; }
    public String getGender() { return gender; }
    public String getBreed() { return breed; }
    public String getAllergies() { return allergies; }
    public String getMedications() { return medications; }
    public String getVaccinations() { return vaccinations; }
    public String getPrimaryVetContact() { return primaryVetContact; }
    public String getDiet() { return diet; }
    public String getIdentification() { return identification; }
    public String getImageUrl() { return imageUrl; }
    public List<String> getReminders() { return reminders; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setDob(String dob) { this.dob = dob; }
    public void setWeight(String weight) { this.weight = weight; }
    public void setSpecies(String species) { this.species = species; }
    public void setGender(String gender) { this.gender = gender; }
    public void setBreed(String breed) { this.breed = breed; }
    public void setAllergies(String allergies) { this.allergies = allergies; }
    public void setMedications(String medications) { this.medications = medications; }
    public void setVaccinations(String vaccinations) { this.vaccinations = vaccinations; }
    public void setPrimaryVetContact(String primaryVetContact) { this.primaryVetContact = primaryVetContact; }
    public void setDiet(String diet) { this.diet = diet; }
    public void setIdentification(String identification) { this.identification = identification; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setReminders(List<String> reminders) { this.reminders = reminders; }
}
