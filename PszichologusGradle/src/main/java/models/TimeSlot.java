package models;

import java.io.Serializable;
import java.time.*;
public class TimeSlot implements Serializable {
	private final Specialization specialization;
	private final String slotId;
	private final Psychologist psychologist;
	private final LocalDateTime startTime;
	private final int durationMinutes;
	private final ConsultationType type;
	private final int price;
	private boolean booked;
	private boolean active;
	
	
	public TimeSlot (String slotId, Psychologist psychologist, Specialization specialization, LocalDateTime startTime, int durationMinutes, ConsultationType type, int price) {
		this.specialization = specialization;
		this.slotId = slotId;
		this.psychologist = psychologist;
		this.startTime = startTime;
		this.durationMinutes = durationMinutes;
		this.type = type;
		this.price = price;
	}
	public LocalDateTime getSessionEndTime(){
		return startTime.plusMinutes (durationMinutes);
	}
	
	public void setActive (boolean active) {
		this.active = active;
	}
	
	public void setInactive(boolean active){
		this.active = false;
	}
	
	public String getSlotId () {
		return slotId;
	}
	
	public void setBooked(boolean booked){
		this.booked = true;
	}
	
	public LocalDateTime getStartTime(){
		return startTime;
	}
	
	public Psychologist getPsychologist () {
		return psychologist;
	}
	
	public Specialization getSpecialization () {
		return specialization;
	}
	
	public int getPrice () {
		return price;
	}
	
	public ConsultationType getType () {
		return type;
	}
	
	public int getDurationMinutes () {
		return durationMinutes;
	}
	
	public boolean isBooked () {
		return booked;
	}
	public boolean vanAtfedes(TimeSlot otherTS) {
		return getStartTime().isBefore (otherTS.getSessionEndTime ()) || otherTS.getStartTime().isBefore (getSessionEndTime ());
	}
	public boolean isActive () {
		return active;
	}
	public boolean isBookable() {
		return LocalDateTime.now ().isBefore (getStartTime ());
		
	}
	
}
