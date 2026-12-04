package models;

public class Specialization {
	private String name;
	private String specId;
	private String description;
	private boolean active;
	
	public Specialization (String specId, String name, String description) {
		this.specId = specId;
		this.name = name;
		this.description = description;
		active = true;
		
	}
	
	public boolean isActive () {
		return active;
	}
	
	public String getName () {
		return name;
	}
	
	public String getSpecId () {
		return specId;
	}
	
	public void setActive (boolean active) {
		this.active = active;
	}
	
	public void setDescription (String description) {
		this.description = description;
	}
	
	public void setSpecId (String specId) {
		this.specId = specId;
	}
	
	public void setName (String name) {
		this.name = name;
	}
	
	public String getDescription () {
		return description;
	}
}
