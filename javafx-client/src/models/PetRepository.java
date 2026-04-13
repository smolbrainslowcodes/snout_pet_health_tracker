package models;

import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory overlay keyed by server pet id: preserves reminders and extra profile fields
 * while lists are loaded from the API.
 */
public class PetRepository {

    private static PetRepository instance;
    private final ConcurrentHashMap<Long, Pet> byId = new ConcurrentHashMap<>();

    private PetRepository() {
    }

    public static PetRepository getInstance() {
        if (instance == null) {
            instance = new PetRepository();
        }
        return instance;
    }

    public Pet upsertFromApi(Pet incoming) {
        if (incoming.getId() == null) {
            return incoming;
        }
        return byId.compute(incoming.getId(), (id, existing) -> {
            if (existing == null) {
                return incoming;
            }
            existing.syncFromApi(incoming);
            return existing;
        });
    }

    public void putFull(Pet p) {
        if (p.getId() != null) {
            byId.put(p.getId(), p);
        }
    }

    public void remove(long id) {
        byId.remove(id);
    }

    public void clearSession() {
        byId.clear();
    }
}
