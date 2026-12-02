package models;

import java.util.UUID;

public class User {

	private final String username;
	private final Szerepkor szerepkor;
	
	public User (String username, Szerepkor szerepkor) {
		this.username = username;
		this.szerepkor = szerepkor;
	}
	
	public String getUsername () {
		return username;
	}
	
	public Szerepkor getSzerepkor () {
		return szerepkor;
	}
	
}
