package com.canteen.ui;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    public String roll; // used as username
    public String name;
    public String email;
    public String password;

    public User(String roll, String name, String email, String password) {
        this.roll = roll;
        this.name = name;
        this.email = email;
        this.password = password;
    }
}
