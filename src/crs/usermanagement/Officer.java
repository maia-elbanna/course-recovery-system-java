package crs.usermanagement;
public class Officer extends User {
    public Officer(String username, String password, String status, String email) {
        super(username, password, status, email);
    }
    @Override
    public String getRole() { return "Officer"; }
}



