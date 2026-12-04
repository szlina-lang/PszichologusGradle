package models;

import repository.TimeSlotRepository;

public class Client{
	public String clientId;
	protected String name;
	protected String email;
	protected String phone;
	
	public Client (String clientId, String name, String email, String phone) {
		this.clientId = clientId;
		this.name = name;
		this.email = email;
		this.phone = phone;
	}
	
	public String getClientId () {
		return clientId;
	}
	
	public String getName () {
		return name;
	}
	
	public String getEmail () {
		return email;
	}
	
	public String getPhone () {
		return phone;
	}
}
