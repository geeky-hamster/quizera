package com.tcet.quizera.modal;

public class User {
    private int id;
    private String username;
    private String password;
    private String role;
    private String email;
    private String created_at;

    //constructor
    public User(int id, String username, String password, String role, String email, String created_at) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
        this.created_at = created_at;
    }

    //constructor for register
    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = "user";
    }


    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getEmail() { return email; }
    public String getCreated_at() { return created_at; }
}