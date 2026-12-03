package repository;

import models.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BookingRepository {
	public List<Booking> bookingList = new ArrayList<> ();
	public static String bookingId;
	
	protected BookingRepository () {
	}
	
	private static final BookingRepository instance = new BookingRepository ();
	
	public static BookingRepository getInstance () {
		return instance;
	}
	
	public void add (Booking newBooking) {
		bookingList.add (newBooking);
	}
	
	public void remove (Booking b) {
		bookingList.remove (b);
	}
	
	public static String generateBookingIdUponBooking () {
		
		int i = 0;
		i++;
		bookingId = "BOOK50" + i + "C";
		return bookingId;
		
	}
	
	//Visszaadja az összes aktív foglalást
	public List<Booking> getActiveBookingList () {
		return bookingList.stream ().filter (booking -> booking.getStatus ().equals (BookingStatus.confirmed)).toList ();
	}
	
	//Visszaadja az összes aktív foglalást, pszichológusonként
	public List<Booking> searchActiveBookingByPsychologist (Psychologist p) {
		return getActiveBookingList ().stream ().filter (booking -> Objects.equals (booking.getTimeSlot ().getPsychologistId (), p.getPsychologistId ())).toList ();
	}
	
	/*
	ezzel most a kliens saját foglalásainak megtekintését akarnám, viszont az kérdőjeles, hogy itt most csak azokat a
	foglalásokat akarja megtekinteni, ami lesz még neki, vagy azokat is, ami a jövőben volt?
	 */
	public List<Booking> searchBookingsByClient (Client client) {
		return bookingList.stream ().filter (booking1 -> booking1.getClient ().equals (client)).toList ();
	}
	
	//
	public List<Booking> searchBookingsByPeriod(LocalDate start, LocalDate end){
		return bookingList.stream ().filter
				(booking -> !booking.getTimeSlot ().getStartTime ().toLocalDate ().isBefore (start)
				&& (!booking.getTimeSlot ().getStartTime ().toLocalDate ().isAfter (end))).toList ();
	}
	
	public List<Booking> searchBookingByPsychologist(Psychologist p){
		return bookingList.stream ().filter
				(booking -> booking.getTimeSlot ().getPsychologistId ().equals (p)).toList ();
	}
	
	
}
	

