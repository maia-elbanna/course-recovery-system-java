package crs.usermanagement;

public abstract class User {
    protected String username;
    protected String password;
    protected String status;
    protected String email;

    public User(String username, String password, String status, String email) {
        this.username = username;
        this.password = password;
        this.status = status;
        this.email = email;
    }

    public abstract String getRole();

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getStatus() { return status; }
    public String getEmail() { return email; }

    public void setPassword(String password) { this.password = password; }
    public void setStatus(String status) { this.status = status; }

    public String totxt() {
        return username + "," + password + "," + getRole() + "," + status + "," + email;
    }

    @Override
    public String toString() {
        return username + " (" + getRole() + ")";
    }
}
