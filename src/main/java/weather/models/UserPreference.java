package weather.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class UserPreference {
    @Id
    private Long userId;
    private int days;

    public UserPreference() {}
    public UserPreference(Long userId, int days) {
        this.userId = userId;
        this.days = days;
    }

    public void setUserId(Long userId){this.userId = userId;}
    public Long getUserId() {return userId;}
    public void setDays(int days){this.days = days;}
    public int getDays() {return days;}
}
