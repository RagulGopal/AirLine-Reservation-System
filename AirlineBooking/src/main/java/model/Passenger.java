package model;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents a registered passenger in the airline system.
 */
public class Passenger {

    private String passengerId;
    private String name;
    private String email;
    private String phone;
    private LocalDateTime registeredAt;

    // -------------------------------------------------------
    // Constructors
    // -------------------------------------------------------
    public Passenger() {}

    public Passenger(String passengerId, String name, String email, String phone, LocalDateTime registeredAt) {
        this.passengerId = passengerId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.registeredAt = registeredAt;
    }

    // -------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------
    public String getPassengerId() { return passengerId; }
    public void setPassengerId(String passengerId) { this.passengerId = passengerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }

    // -------------------------------------------------------
    // JSON-compatible map representation
    // -------------------------------------------------------
    public Map<String, Object> toJsonObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("passengerId", passengerId);
        map.put("name", name);
        map.put("email", email);
        map.put("phone", phone);
        map.put("registeredAt", registeredAt != null ? registeredAt.toString() : null);
        return map;
    }

    @Override
    public String toString() {
        return "Passenger{" +
                "passengerId='" + passengerId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", registeredAt=" + registeredAt +
                '}';
    }
}
