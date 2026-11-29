package Model;

import java.time.LocalDate;

public class Voter {

    private String voterId;
    private String firstName;
    private String lastName;
    private LocalDate birthdate;
    private boolean registered;

    public Voter(String voterId, String firstName,
                 String lastName, LocalDate birthdate,
                 boolean registered) {

        this.voterId = voterId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthdate = birthdate;
        this.registered = registered;
    }

    public String getVoterId() {
        return voterId;
    }

    public void setVoterId(String voterId) {
        this.voterId = voterId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getName() {
        return firstName + " " + lastName;
    }

    public LocalDate getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(LocalDate birthdate) {
        this.birthdate = birthdate;
    }

    public boolean isRegistered() {
        return registered;
    }

    public void setRegistered(boolean registered) {
        this.registered = registered;
    }
}