package model;

public class Utente {
    private int id;
    private String username;
    private String password;

    public Utente(int id, String username, String passwordHash) {
        this.id = id;
        this.username = username;
        this.password = passwordHash;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }


}