package service;

import models.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.BookingRepository;
import repository.PsychologistRepository;
import repository.TimeSlotRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookingManagerServiceTest {
	
	public Psychologist psychologist;
	public Specialization specialization;
	LocalDateTime startDateOne;
	TimeSlot tsOne;
	Client client;
	TimeSlotService timeSlotService = new TimeSlotService ();
	TimeSlotRepository timeSlotRepository = TimeSlotRepository.getInstance ();
	BookingManagerService bookingManagerService = new BookingManagerService ();
	BookingRepository bookingRepository = BookingRepository.getInstance ();
	PsychologistRepository psychologistRepository = PsychologistRepository.getInstance ();
	
	@BeforeEach
	void setUp () {
		specialization = new Specialization ("SPEC03", "Your random spec", "Your description to this spec");
		List<Specialization> specializations = new ArrayList<> ();
		specializations.add (specialization);
		psychologist = new Psychologist ("PSY03", "Your randm name", "idk@gmail.com", "+36xxxxxxxx", (ArrayList<Specialization>) specializations);
		psychologistRepository.add (psychologist);
		startDateOne = LocalDateTime.of (2027,12,3,14, 15);
		tsOne = new TimeSlot ("SLOT11",psychologist,specialization, startDateOne,50, ConsultationType.online,21000);
		timeSlotRepository.add (tsOne);
		tsOne.setActive (true);
		tsOne.setBooked (false);
		
	}
	
	@Test
	void foglalaskorRepoba () {
		int initBookingRepoDb = bookingRepository.bookingList.size ();
		bookingManagerService.foglal (client,tsOne);
		int bookingRepoAfterCreation = bookingRepository.bookingList.size ();
		assertNotEquals (initBookingRepoDb, bookingRepoAfterCreation);
	}
	
	@Test
	void nemLehetStatustModositani(){
		Booking booking = bookingManagerService.foglal (client,tsOne);
		bookingManagerService.noShowConsultation (booking);
		assertThrows (IllegalStateException.class, ()-> {booking.setStatus (BookingStatus.confirmed);});
		
		LocalDateTime startDateTwo = LocalDateTime.of (2026,12,21,15,15);
		TimeSlot tsTwo = new TimeSlot ("SLOTATFED",psychologist,specialization,startDateTwo,80,ConsultationType.online,20000);
		tsTwo.setActive (true);
		tsTwo.setBooked (false);
		timeSlotRepository.add (tsTwo);
		Booking booking1 = bookingManagerService.foglal (client,tsTwo);
		bookingManagerService.completeConsultation (booking1);
		assertThrows (IllegalStateException.class, ()-> {booking1.setStatus (BookingStatus.confirmed);});
	}
	
	@Test
	void marLefoglaltTimeSlot(){
		tsOne.setBooked (true);
		assertThrows (IllegalStateException.class,() -> {bookingManagerService.foglal (client,tsOne);});
	}
	
	@Test
	void inaktivaltPsychologisthozBooking(){
		psychologist.setActive (false);
		assertThrows (IllegalStateException.class, ()->{bookingManagerService.foglal (client,tsOne);});
	}
	
	@Test
	void lemondaskorFelaszabadulTimeSlot(){
		Booking booking = bookingManagerService.foglal (client,tsOne);
		bookingManagerService.lemond (booking);
		assertFalse (tsOne.isBooked ());
		assertEquals (BookingStatus.cancelled,booking.getStatus ());
	}
}