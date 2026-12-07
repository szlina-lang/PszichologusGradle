package service;

import models.ConsultationType;
import models.Psychologist;
import models.Specialization;
import models.TimeSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.TimeSlotRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TimeSlotServiceTest {
	
	public Psychologist psychologist;
	public Specialization specialization;
	LocalDateTime startDateOne;
	LocalDateTime startDateTwo;
	TimeSlot tsOne;
	TimeSlot tsTwo;
	TimeSlotService timeSlotService = new TimeSlotService ();
	TimeSlotRepository timeSlotRepository = TimeSlotRepository.getInstance ();
	
	@BeforeEach
	void setUp () {
		
		specialization = new Specialization ("SPEC03", "Your random spec", "Your description to this spec");
		List<Specialization> specializations = new ArrayList<> ();
		specializations.add (specialization);
		psychologist = new Psychologist ("PSY03", "Your randm name", "idk@gmail.com", "+36xxxxxxxx", (ArrayList<Specialization>) specializations);
		startDateOne = LocalDateTime.of (2027,12,3,14, 15);
		tsOne = new TimeSlot ("SLOT11",psychologist,specialization, startDateOne,50, ConsultationType.online,21000);
		timeSlotRepository.add (tsOne);
		tsOne.setActive (true);
		tsOne.setBooked (false);
	}
	
	@Test
	void isBookable () {
		assertTrue (tsOne.isBookable ());
		
		tsOne.setActive (false);
		assertFalse (tsOne.isBookable ());
		
		tsOne.setActive (true);
		tsOne.setBooked (true);
		assertFalse (tsOne.isBookable ());
		
		startDateTwo = LocalDateTime.of (2026,11,21,15,12);
		tsTwo = new TimeSlot ("SLOTPASSED",psychologist,specialization,startDateTwo,80,ConsultationType.online,20000);
		tsTwo.setActive (true);
		tsTwo.setBooked (false);
		assertFalse (tsTwo.isBookable ());
	}
	
	@Test
	void vanAtfedes(){
		startDateTwo = LocalDateTime.of (2027,12,3,14, 30);
		tsTwo = new TimeSlot ("SLOTATFED",psychologist,specialization,startDateTwo,80,ConsultationType.online,20000);
		assertTrue (tsTwo.vanAtfedes (tsOne));
	}
	@Test
	void isCancellable() {
		LocalDateTime cancelTest1 = LocalDateTime.of (2027,12,1,17,30);
		assertTrue (timeSlotService.isCancellable (tsOne,cancelTest1));
		LocalDateTime cancelTest2 = LocalDateTime.of (2027,12,3,9, 15);
		assertFalse (timeSlotService.isCancellable (tsOne,cancelTest2));
	}
	
	
	@Test
	void haAtfedesVanNeHozzaLetre (){
	    startDateTwo = LocalDateTime.of (2027,12,3,14, 30);
		int initimeSlotRepoDb = timeSlotRepository.list ().size ();
		assertThrows (IllegalStateException.class,() ->{timeSlotService.createTimeSlot (psychologist,specialization,startDateTwo,80,ConsultationType.online,20000);});
		int timeSlotRepoAfterFailedCreation = timeSlotRepository.list ().size ();
		assertEquals (initimeSlotRepoDb, timeSlotRepoAfterFailedCreation);
	}
	
	
}