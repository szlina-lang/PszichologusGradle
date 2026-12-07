package service;

import models.*;
import repository.BookingRepository;
import repository.PsychologistRepository;
import repository.WaitingListRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class BookingManagerService {
	public BookingRepository bookingRepository = BookingRepository.getInstance ();
	public PsychologistRepository psyRepository = PsychologistRepository.getInstance ();
	public WaitingListRepository waitingListRepository = WaitingListRepository.getInstance ();
	public TimeSlotService timeSlotService = new TimeSlotService ();
	public WaitingListService waitingListService = new WaitingListService ();
	
	public BookingManagerService () {
	}
	
	public void lemond (Booking b) {
		LocalDateTime now = LocalDateTime.now ();
		if (b.getStatus () != BookingStatus.confirmed) {
			throw new IllegalStateException ("Your booking is currently not in a confirmed status, therefore you cannot cancel it!");
		}
		if (!timeSlotService.isCancellable (b.getTimeSlot (), now)) {
			throw new IllegalStateException ("The booking cannot be cancelled within 24 hours prior to the appointment!");
		}
		b.setStatus (BookingStatus.cancelled);
		b.setCancelledAt (now);
		b.setCancelledWithinFreeWindow (true);
		b.getTimeSlot ().setBooked (false);
		
		
		offerTimeSlotOfCancelledBookingToWaitingList (b.getTimeSlot ());
	}
	
	public void offerTimeSlotOfCancelledBookingToWaitingList (TimeSlot timeSlot) {
		List<WaitingListItem> possibleWaitingListItems = waitingListService.getSortedMatchingWLItems (timeSlot);
		
		for (WaitingListItem waitingListItem : possibleWaitingListItems) {
			try {
				foglal (waitingListItem.getClient (), timeSlot);
				waitingListItem.setStatus (WaitingListActivity.inactive);
				return;
			} catch (IllegalStateException e) {
				System.out.println (waitingListItem.getWaitId () + " could not be booked.");
			}
		}
	}
	
	public Booking foglal (Client client, TimeSlot timeSlot) {
		
		if (timeSlot.isBooked ()) {
			throw new IllegalStateException ("This time slot had been already booked");
		}
		else if (!timeSlot.isActive ()) {
			throw new IllegalStateException ("This time slot is inactive so it cannot be booked");
		}
		else if (!timeSlot.isBookable ()) {
			throw new IllegalStateException ("The selected time slot has already started");
		}
		else if (!(psyRepository.getPsychologistById (timeSlot.getPsychologist ().getPsychologistId ())).isActive ()) {
			throw new IllegalStateException ("Currently you cannot book an appointment to the selected psychologist");
		}
		else if (!timeSlot.getSpecialization ().isActive ()) {
			throw new IllegalStateException ("Currently you cannot book an appointment for the selected specialization field");
		}
		
		String bookingId = "BOOK" + UUID.randomUUID ();
		
		Booking newBooking = new Booking (bookingId, timeSlot, client, LocalDateTime.now (), timeSlot.getPrice (), BookingStatus.confirmed, null, null);
		
		bookingRepository.add (newBooking);
		timeSlot.setBooked (true);
		System.out.println ("The chosen time slot has been booked.");
		
		return newBooking;
			/*itt az a spec, hogy a  kliens, az idősáv, a foglalás időpontja és a státusz adatait kell
				returnolnie, ez így teljesül?
			 */
	}
	
	public List<Booking> getEndedBookings (Psychologist psychologist) {
		return bookingRepository.getEndedBookingsByPsychologist (psychologist);
	}
	
	public void completeConsultation (Booking b) {
		b.setStatus (BookingStatus.completed);
	}
	
	public void noShowConsultation (Booking b) {
		b.setStatus (BookingStatus.no_show);
	}
	
	public List<Booking> getAllActiveBookingByPsychologist (Psychologist psychologist) {
		return bookingRepository.searchActiveBookingByPsychologist (psychologist);
	}
	
	public List<Booking> getAllBookingByClient (Client client) {
		return bookingRepository.searchBookingsByClient (client);
	}
	
	
}
