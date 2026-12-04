package models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class WaitingListItem {
	public String waitId;
	public Client client;
	public Psychologist psychologist;
	public Specialization specialization;
	LocalDate preferredStartDate;
	LocalDate preferredEndDate;
	LocalDateTime createdAt;
	public WaitingListActivity status;
	
	public WaitingListItem (String waitId, Client client, Psychologist psychologist, Specialization specialization, LocalDate preferredStartDate, LocalDate preferredEndDate, LocalDateTime createdAt, WaitingListActivity status) {
		this.waitId = waitId;
		this.client = client;
		this.psychologist = psychologist;
		this.specialization = specialization;
		this.preferredStartDate = preferredStartDate;
		this.preferredEndDate = preferredEndDate;
		this.createdAt = createdAt;
		this.status = status;
	}
	
	public Client getClient () {
		return client;
	}
	
	public Psychologist getPsychologist () {
		return psychologist;
	}
	
	public Specialization getSpecialization () {
		return specialization;
	}
	
	public void setPsychologist (Psychologist psychologist) {
		this.psychologist = psychologist;
	}
	
	public void setSpecialization (Specialization specialization) {
		this.specialization = specialization;
	}
	
	public LocalDate getPreferredStartDate () {
		return preferredStartDate;
	}
	
	public LocalDate getPreferredEndDate () {
		return preferredEndDate;
	}
	
	public LocalDateTime getCreatedAt () {
		return createdAt;
	}
	
	public WaitingListActivity getStatus () {
		return status;
	}
	
	public void setStatus (WaitingListActivity status) {
		this.status = status;
	}
	
	public String getWaitId () {
		return waitId;
	}
	
	public boolean isPsychologistSet () {
		return getPsychologist () != null;
	}
	
	public boolean isSpecializationSet () {
		return getSpecialization () != null;
	}
	
}
