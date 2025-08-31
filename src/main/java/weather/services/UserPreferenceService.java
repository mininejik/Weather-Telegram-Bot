package weather.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import weather.models.UserPreference;
import weather.repositories.UserPreferenceRepository;

import java.util.Optional;

@Service
public class UserPreferenceService {
    @Autowired
    private UserPreferenceRepository repository;

    //if doesn't exist, then returns default with 7 days
    public UserPreference getPreference(Long userId) {
        return repository.findById(userId)
                .orElseGet(() -> {
                    UserPreference pref = new UserPreference();
                    pref.setUserId(userId);
                    pref.setDays(7);
                    return pref;
                });
    }

    public void updatePreference(Long userId, int newDays) {
        UserPreference pref = getPreference(userId);
        pref.setDays(newDays);
        repository.save(pref);
    }
}
