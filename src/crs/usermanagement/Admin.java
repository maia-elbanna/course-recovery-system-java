package crs.usermanagement;

public class Admin extends User {
    public Admin(String username, String password, String status, String email) {
        super(username, password, status, email);
    }

    @Override
    public String getRole() { return "Admin"; }
}