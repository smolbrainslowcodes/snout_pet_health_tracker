package models;

import com.pethealthtracker.app.api.dto.PetPayload;

import java.util.ArrayList;
import java.util.List;

public class Pet {

    private Long id;
    private int apiAge;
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
    private String ownerName;
    private List<String> reminders;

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

    public static Pet fromPayload(PetPayload p) {
        Pet pet = new Pet();
        pet.setId(p.getId());
        pet.setApiAge(p.getAge());
        pet.setName(p.getName() != null ? p.getName() : "—");
        pet.setSpecies(p.getSpecies() != null ? p.getSpecies() : "—");
        pet.setBreed(p.getSpecies() != null ? p.getSpecies() : "—");
        pet.setGender(p.getAge() + " yrs");
        pet.setWeight("—");
        pet.setDob("—");
        pet.setAllergies("—");
        pet.setMedications("—");
        pet.setVaccinations("—");
        pet.setPrimaryVetContact("—");
        pet.setDiet("—");
        pet.setIdentification(p.getOwnerName() != null ? "Owner: " + p.getOwnerName() : "—");
        pet.setOwnerName(p.getOwnerName());
        pet.setImageUrl(placeholderForSpecies(p.getSpecies()));
        pet.setReminders(new ArrayList<>());
        return pet;
    }

    /**
     * Merges server fields from a fresh {@link #fromPayload} instance into this object (keeps local extras).
     */
    public void syncFromApi(Pet api) {
        if (api.getName() != null) {
            setName(api.getName());
        }
        if (api.getSpecies() != null) {
            String prevSpecies = getSpecies();
            String prevBreed = getBreed();
            setSpecies(api.getSpecies());
            if (prevBreed == null || prevBreed.isBlank() || prevBreed.equals(prevSpecies)) {
                setBreed(api.getSpecies());
            }
        }
        setGender(api.getGender());
        setApiAge(api.getApiAge());
        setOwnerName(api.getOwnerName());
        setImageUrl(api.getImageUrl());
    }

    private static String placeholderForSpecies(String species) {
        if (species == null) {
            return "https://place-puppy.com/300x300";
        }
        String s = species.toLowerCase();
        if (s.contains("cat")) {
            return "https://placekitten.com/300/300";
        }
        if (s.contains("bird") || s.contains("parrot")) {
            return "https://via.placeholder.com/300x300?text=Bird";
        }
        return "https://place-puppy.com/300x300";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getApiAge() {
        return apiAge;
    }

    public void setApiAge(int apiAge) {
        this.apiAge = apiAge;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getName() {
        return name;
    }

    public String getDob() {
        return dob;
    }

    public String getWeight() {
        return weight;
    }

    public String getSpecies() {
        return species;
    }

    public String getGender() {
        return gender;
    }

    public String getBreed() {
        return breed;
    }

    public String getAllergies() {
        return allergies;
    }

    public String getMedications() {
        return medications;
    }

    public String getVaccinations() {
        return vaccinations;
    }

    public String getPrimaryVetContact() {
        return primaryVetContact;
    }

    public String getDiet() {
        return diet;
    }

    public String getIdentification() {
        return identification;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public List<String> getReminders() {
        return reminders;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public void setMedications(String medications) {
        this.medications = medications;
    }

    public void setVaccinations(String vaccinations) {
        this.vaccinations = vaccinations;
    }

    public void setPrimaryVetContact(String primaryVetContact) {
        this.primaryVetContact = primaryVetContact;
    }

    public void setDiet(String diet) {
        this.diet = diet;
    }

    public void setIdentification(String identification) {
        this.identification = identification;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setReminders(List<String> reminders) {
        this.reminders = reminders;
    }
}
