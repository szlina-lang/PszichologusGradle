package service;

import models.ConsultationType;
import models.Psychologist;
import models.Specialization;
import models.TimeSlot;
import repository.PsychologistRepository;
import repository.TimeSlotRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class TimeSlotService {
	private TimeSlotRepository timeSlotRepository = TimeSlotRepository.getInstance ();
	private PsychologistRepository psychologistRepository = PsychologistRepository.getInstance ();
	
	public List<TimeSlot> list (){
		return timeSlotRepository.list ();
	}
	
	public TimeSlot createTimeSlot (Psychologist psychologist, Specialization spec, LocalDateTime start, int dur, ConsultationType type, int price) {
		
		
		if (!psychologist.isActive ()) {
			throw new IllegalStateException ("The psychologist is inactive");
		}
		if (!spec.isActive () || !psychologist.getPsychologistSpecializations ().contains (spec)) {
			throw new IllegalArgumentException ("You are not licensed for this specialization");
		}
		if (start.isBefore (LocalDateTime.now ())) {
			throw new IllegalArgumentException ("You cannot create a timeslot for a time in the past");
		}
		String slotId = "SLOT" + UUID.randomUUID ();
		TimeSlot newTimeSlot = new TimeSlot (slotId, psychologist, spec, start, dur, type, price);
		newTimeSlot.setBooked (false);
		newTimeSlot.setActive (true);
		
		for (TimeSlot marFelvett : timeSlotRepository.searchTimeslotsByPsychologist (psychologist)) {
			if (marFelvett.isActive ()&& marFelvett.vanAtfedes (newTimeSlot)) {
				throw new IllegalStateException ("There is an overlap with an active time slot");
			}
		}
		timeSlotRepository.add (newTimeSlot);
		return newTimeSlot;
	}
	
	protected boolean isCancellable (TimeSlot timeSlot, LocalDateTime now) {
		LocalDateTime consultationStartTime = timeSlot.getStartTime ();
		LocalDateTime latestCancelTime = consultationStartTime.minusHours (24);
		
		return !now.isAfter (latestCancelTime);
	}
	
	public List<TimeSlot> getAllTimeSlotByPsychologist (Psychologist psychologist) {
		return timeSlotRepository.searchTimeslotsByPsychologist (psychologist);
	}
	
	public List<TimeSlot> getBookableTimeSlotBySpecialization (Specialization specialization){
		return timeSlotRepository.searchTimeslotsBySpecialization (specialization);
	}
	
	public List<TimeSlot> getAllTimeSlotByDate (LocalDate date){
		return timeSlotRepository.searchTimeslotsByDate (date);
	}
	public List<TimeSlot> getAllBookableTimeSlot(){
		return timeSlotRepository.getBookableTimeSlots ();
	}
	public List<TimeSlot> getAllBookableTimeSlotByPsychologist (Psychologist p){
		return timeSlotRepository.searchBookableTimeSlotsByPsychologist (p);
	}
	
}
