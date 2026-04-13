package models;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PetRepository {
    private static PetRepository instance;
    private final ObservableList<Pet> pets;

    private PetRepository() {
        pets = FXCollections.observableArrayList();
        // Load default dummy data
        pets.addAll(
            new Pet("Buddy", "2020-05-14", "65 lbs", "Dog", "Male", "Golden Retriever", "None", 
                    "Heartworm Preventative", "Rabies (exp 2026), DHPP", "Dr. Smith (555-0199)", 
                    "Purina Pro Plan", "Microchip 9810200000", "", 
                    new ArrayList<>(Arrays.asList("Upcoming Vet Appointment: May 20th", "Heartworm pill due in 3 days"))),
            new Pet("Luna", "2021-11-03", "28 lbs", "Dog", "Female", "French Bulldog", "Chicken", 
                    "Apoquel", "Rabies, Bordetella", "Dr. Jones (555-0288)", 
                    "Salmon limited ingredient", "Tag #1234", "", 
                    new ArrayList<>(Arrays.asList("Give Apoquel daily")))
        );
    }

    public static PetRepository getInstance() {
        if (instance == null) {
            instance = new PetRepository();
        }
        return instance;
    }

    public ObservableList<Pet> getPets() {
        return pets;
    }

    public void addPet(Pet pet) {
        pets.add(pet);
    }

    public void updatePet(Pet oldPet, Pet newPet) {
        int index = pets.indexOf(oldPet);
        if (index != -1) {
            pets.set(index, newPet);
        }
    }

    public void removePet(Pet pet) {
        pets.remove(pet);
    }
}
