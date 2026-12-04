package models;

import repository.TimeSlotRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Psychologist {
	protected String name;
	protected String email;
	protected String phone;
	public User user;
	public String psychologistId;
	public ArrayList<Specialization> psychologistSpecializations = new ArrayList<> ();
	public boolean active;
	
	public Psychologist (String psychologistId, String name, String email, String phone, ArrayList<Specialization> specializations) {
		this.psychologistId = psychologistId;
		this.name = name;
		if (email != null){
			this.email = email;
		}
		this.phone = phone;
		this.psychologistSpecializations = specializations;
		active = true;
	}
	public void setName(String name){
		this.name = name;
	}
	
	public void setEmail(String emailAddress){
		this.email = emailAddress;
	}
	
	public void setPhone(String phoneNum){
		this.phone = phoneNum;
	}
	
	public boolean isActive () {
		return active;
	}
	
	public void setActive (boolean active) {
		this.active = active;
	}
	
	public void setPSpecializations (ArrayList<Specialization> psychologistSpecializations) {
		this.psychologistSpecializations = psychologistSpecializations;
	}
	
	public boolean hasActiveSpecialization() {
		return psychologistSpecializations.stream ().anyMatch (Specialization::isActive);
	}
	
	public String getPsychologistId () {
		return psychologistId;
	}
	public String getPsycholigistName(){
		return name;
	}
	
	public ArrayList<Specialization> getPsychologistSpecializations () {
		return psychologistSpecializations;
	}
	
	public User getUser () {
		return user;
	}
	
}
