package repository;

import models.Psychologist;
import models.Specialization;
import models.TimeSlot;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.util.Objects;

public class TimeSlotRepository {
	protected TimeSlotRepository () {}
	
	private static final TimeSlotRepository instance = new TimeSlotRepository ();
	
	public static TimeSlotRepository getInstance () {
		return instance;
	}
	public List<TimeSlot> ts = new ArrayList<> ();
	
	public void add (TimeSlot newTimeSlot) {
		ts.add (newTimeSlot);
	}
	
	public List<TimeSlot> list () {
			return ts.stream ().toList ();
	}
	
	//ezzel listázzuk azokat a TimeSlotokat, amelyek időben később vannak, mint a jelenlegi idő + nem foglaltak és aktívak
	public List<TimeSlot> getBookableTimeSlots () {
		return ts.stream ().filter (TimeSlot::isBookable).toList ();
	}
	
	
	//itt a jelenlegi időnél későbbi TimeSlotokat listázzuk, pszichológusonként
	public List<TimeSlot> searchTimeslotsByPsychologist (Psychologist p) {
		return ts.stream ()
				.filter (timeSlot -> Objects.equals (timeSlot.getPsychologist ().getPsychologistId (), p.getPsychologistId ())).toList ();
	}
	public List<TimeSlot> searchBookableTimeSlotsByPsychologist (Psychologist p){
		return getBookableTimeSlots ().stream ().filter (timeSlot -> timeSlot.getPsychologist ().equals (p)).toList ();
	}
	
	//itt a jelenlegi időnél későbbi TimeSlotokat listázzuk, specializációnként
	public List<TimeSlot> searchTimeslotsBySpecialization (Specialization s) {
		return getBookableTimeSlots ().stream ()
				.filter (timeSlot -> timeSlot.getSpecialization () == s).toList ();
	}
	
	//itt a jelenlegi időnél későbbi TimeSlotokat listázzuk, a keresésnél megadott dátum szerint
	public List<TimeSlot> searchTimeslotsByDate (LocalDate day) {
		return getBookableTimeSlots ().stream ()
				.filter (timeSlot -> timeSlot.getStartTime().toLocalDate ().equals (day)).toList ();
	}
	
	//Kihasználtsághoz: megadott időszak alatt hány idősávja volt egy pszichológusnak
	public List<TimeSlot> searchTimeSlotsByPsychologistAndPeriod (Psychologist p, LocalDate startDate, LocalDate endDate){
		return ts.stream ().filter
					(timeSlot -> (!timeSlot.getStartTime ().toLocalDate ().isBefore (startDate))
					&& (!timeSlot.getStartTime ().toLocalDate ().isAfter (endDate))
					&& timeSlot.getPsychologist ().equals (p)).toList ();
		
		/*
		itt kvázi csinálhatnám azt is, hogy a már pszichológusra rászűrt timeSlotokra szűrök még rá idő szerint
		
		return searchTimeslotsByPsychologist(p).stream ().filter
				(timeSlot -> (!timeSlot.getStartTime ().toLocalDate ().isBefore (startDate))
						&& (!timeSlot.getSessionEndTime ().toLocalDate ().isAfter (endDate))).toList ();
		 */
		
	}
	public List<TimeSlot> searchTimeSlotByPeriod (LocalDate start, LocalDate end){
		return ts.stream ().filter (timeSlot -> !timeSlot.getStartTime ().toLocalDate ().isBefore (start)
						&& (!timeSlot.getStartTime ().toLocalDate ().isAfter (end))).toList ();
	}
	
}
