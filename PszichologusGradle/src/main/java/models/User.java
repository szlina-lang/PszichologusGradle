package models;

import java.util.UUID;

public class User {

	private final String username;
	private final String userId;
	
	public User (String username, String userId) {
		this.username = username;
		this.userId = userId;
	}
	
	public String getUserId () {
		return userId;
	}
	
	public String getUsername () {
		return username;
	}
	
}
