package models;

import java.io.Serializable;
import java.time.*;

public class Booking implements Serializable {
    public String bookingId;
	public TimeSlot timeSlot;
	public Client client;
	LocalDateTime bookedAt;
	public int bookedPrice;
	public BookingStatus status;
	LocalDateTime cancelledAt;
	public boolean cancelledWithinFreeWindow;
	
	
	public Booking (String bookingId, TimeSlot timeSlot, Client client, LocalDateTime bookedAt, int bookedPrice) {
		this.bookingId = bookingId;
		this.timeSlot= timeSlot;
		this.client.clientId = client.clientId;
		this.bookedAt = LocalDateTime.now ();
		this.bookedPrice = bookedPrice;
		setStatus (BookingStatus.confirmed);
	}
	
	public void setCancelledAt (LocalDateTime cancelledAt) {
		this.cancelledAt = cancelledAt;
	}
	
	public void setCancelledWithinFreeWindow (boolean cancelledWithinFreeWindow) {
		this.cancelledWithinFreeWindow = cancelledWithinFreeWindow;
	}
	
	public String getBookingId () {
		return bookingId;
	}
	
	public TimeSlot getTimeSlot () {
		return timeSlot;
	}
	
	public BookingStatus getStatus () {
		return status;
	}
	
	public Client getClient () {
		return client;
	}
	
	public LocalDateTime getBookedAt () {
		return bookedAt;
	}
	
	public void setStatus (BookingStatus status) {
		if (this.status == BookingStatus.completed || this.status == BookingStatus.no_show){
			throw new IllegalStateException ("The status cannot be modified");
		}
		
		this.status = status;
		switch (status){
			case cancelled:
				timeSlot.setInactive (true);
				timeSlot.setBooked (false);
				this.cancelledAt = LocalDateTime.now ();
				//el kellene menteni
				System.out.println("Your appointment has been cancelled");
				break;
			case confirmed:
				timeSlot.setInactive (false);
				timeSlot.setBooked (true);
				// el kellene menteni
				System.out.println ("Your appointment is booked");
				break;
			case completed:
				
			case no_show:
				break;
				
		}
	}
	
}
