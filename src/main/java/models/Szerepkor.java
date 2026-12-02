package models;

import java.util.UUID;

public abstract class Szerepkor {
	public String getId () {
		return id;
	}
	
	private final String id = UUID.randomUUID ().toString ();
	
	
	
	
	protected String name;
	protected String email;
	protected String phone;
	
	public String getName () {
		return name;
	}
}
