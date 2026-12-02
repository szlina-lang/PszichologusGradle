package service;

import models.*;
import repository.BookingRepository;
import repository.PsychologistRepository;
import repository.WaitingListRepository;

import java.time.LocalDateTime;
import java.util.List;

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
		if (!timeSlotService.isCancellable (b.getTimeSlot (), now)) {
			throw new IllegalStateException ("The booking cannot be cancelled within 24 hours prior to the appointment");
		}
		b.setStatus (BookingStatus.cancelled);
		b.setCancelledAt (now);
		b.setCancelledWithinFreeWindow (true);
		
		givetheBookingtoAWLUponLemondas (b);
	}
	
	public void offerCancelledBookingToWaitingList (TimeSlot timeSlot){
		List<WaitingListItem> possibleWaitingListItems = waitingListService.sortFittingWLItemsByCreation (timeSlot);
	}
	
	
	
	/*public void givetheBookingtoAWLUponLemondas(Booking booking){
		if (booking.getStatus ().equals (BookingStatus.cancelled)) {
			TimeSlot timeSlot = booking.getTimeSlot ();
			List<WaitingListItem> possibleTimeSlots = waitingListRepository.searchWLByMatchingTimeSlots (timeSlot);
			List<WaitingListItem> sortedPossibleTimeSlots = sortActiveEntriesByCreation (possibleTimeSlots);
			int i = 0;
			while (i < sortedPossibleTimeSlots.size () && !booking.getStatus ().equals (BookingStatus.confirmed)) {
				WaitingListItem toBeBookedWL = sortedPossibleTimeSlots.get (i);
				try {
					bookingManagerService.foglalWl (toBeBookedWL, timeSlot);
					toBeBookedWL.setStatus (WaitingListActivity.inactive);
					return;
				} catch (IllegalStateException e) {
					System.out.println ("The Booking Waiting List entry " + i + "was unsuccessful.");
				}
				i++;
			}
		}
	}
	
	
	public Booking foglalWl (WaitingListItem matchingFirstWl, TimeSlot timeSlot){
		if (timeSlot.isActive () && !timeSlot.isBooked () && timeSlot.getSpecialization ().isActive ()){
			String bookingId = BookingRepository.generateBookingIdUponBooking ();
			Booking newBooking = new Booking (bookingId, timeSlot, matchingFirstWl.getClient (), LocalDateTime.now (), timeSlot.getPrice ());
			
			bookingRepository.add (newBooking);
			newBooking.setStatus (BookingStatus.confirmed);
			System.out.println ("Based on your active Waiting List entry a booking was issued");
			return newBooking;
		}
		throw new IllegalStateException ("This Waiting List Entry cannot be booked");
	}
	*/
	
	public Booking foglal (Client client, TimeSlot timeSlot) {
		
		if (timeSlot.isBooked ()) {
			throw new IllegalStateException ("This time slot had been already booked");
		}
		else if (!timeSlot.isActive()) {
			throw new IllegalStateException ("This time slot is inactive so it cannot be booked");
		}
		else if (!timeSlot.isBookable ()){
			throw new IllegalStateException ("The selected time slot has already started");
		}
		else if (!(psyRepository.getById (timeSlot.getPsychologistId ())).isActive ()){
			throw new IllegalStateException ("Currently you cannot book an appointment to the selected psychologist");
		}
		else if (!timeSlot.getSpecialization ().isActive ()){
			throw new IllegalStateException ("Currently you cannot book an appointment for the selected specialization field");
		}
		
		String bookingId = BookingRepository.generateBookingIdUponBooking ();
		
		Booking newBooking = new Booking (bookingId, timeSlot, client, LocalDateTime.now (), timeSlot.getPrice ());
		
		bookingRepository.add (newBooking);
		newBooking.setStatus (BookingStatus.confirmed);
		System.out.println ("The chosen time slot has been booked.");
		
		return newBooking;
			/*itt az a spec, hogy a  kliens, az idősáv, a foglalás időpontja és a státusz adatait kell
				returnolnie, ez így teljesül?
			 */
	}
	
	public void closeConsultation (Booking b) {
		b.setStatus (BookingStatus.completed);
	}
	
	public List<Booking> getAllActiveBookingByPsychologist(Psychologist psychologist){
		return bookingRepository.searchActiveBookingByPsychologist (psychologist);
	}
	
	public List<Booking> getAllBookingByClient(Client client){
		return bookingRepository.searchBookingsByClient (client);
	}
	
	
}
