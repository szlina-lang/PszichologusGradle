package repository;

import java.time.LocalDateTime;
import java.util.List;

public class RootObject {
	
	private List<Specialization> specializations;
	private List<Psychologist> psychologists;
	private List<Client> clients;
	private List<TimeSlot> timeSlots;
	private List<Booking> bookings;
	private List<WaitingListItem> waitingList;
	
	public List<Specialization> getSpecializations () {
		return specializations;
	}
	
	public void setSpecializations (List<Specialization> specializations) {
		this.specializations = specializations;
	}
	
	public List<Psychologist> getPsychologists () {
		return psychologists;
	}
	
	public void setPsychologists (List<Psychologist> psychologists) {
		this.psychologists = psychologists;
	}
	
	public List<Client> getClients () {
		return clients;
	}
	
	public void setClients (List<Client> clients) {
		this.clients = clients;
	}
	
	public List<TimeSlot> getTimeSlots () {
		return timeSlots;
	}
	
	public void setTimeSlots (List<TimeSlot> timeSlots) {
		this.timeSlots = timeSlots;
	}
	
	public List<Booking> getBookings () {
		return bookings;
	}
	
	public void setBookings (List<Booking> bookings) {
		this.bookings = bookings;
	}
	
	public List<WaitingListItem> getWaitingList () {
		return waitingList;
	}
	
	public void setWaitingList (List<WaitingListItem> waitingList) {
		this.waitingList = waitingList;
	}
	
	
	static class WaitingListItem {
		private String waitId;
		private String clientId;
		private String psychologistId;
		private String specializationId;
		private String preferredStartDate;
		private String preferredEndDate;
		private String createdAt;
		private String status;
		
		public String getWaitId () {
			return waitId;
		}
		
		public void setWaitId (String waitId) {
			this.waitId = waitId;
		}
		
		public String getClientId () {
			return clientId;
		}
		
		public void setClientId (String clientId) {
			this.clientId = clientId;
		}
		
		public String getPsychologistId () {
			return psychologistId;
		}
		
		public void setPsychologistId (String psychologistId) {
			this.psychologistId = psychologistId;
		}
		
		public String getSpecializationId () {
			return specializationId;
		}
		
		public void setSpecializationId (String specializationId) {
			this.specializationId = specializationId;
		}
		
		public String getPreferredStartDate () {
			return preferredStartDate;
		}
		
		public void setPreferredStartDate (String preferredStartDate) {
			this.preferredStartDate = preferredStartDate;
		}
		
		public String getPreferredEndDate () {
			return preferredEndDate;
		}
		
		public void setPreferredEndDate (String preferredEndDate) {
			this.preferredEndDate = preferredEndDate;
		}
		
		public String getCreatedAt () {
			return createdAt;
		}
		
		public void setCreatedAt (String createdAt) {
			this.createdAt = createdAt;
		}
		
		public String getStatus () {
			return status;
		}
		
		public void setStatus (String status) {
			this.status = status;
		}
		
	}
	
	public static class Booking {
		private String bookingId;
		private String slotId;
		private String clientId;
		private String bookedAt;
		private int bookedPrice;
		private String status;
		private String cancelledAt;
		private Boolean cancelledWithinFreeWindow;
		
		public String getBookingId () {
			return bookingId;
		}
		
		public void setBookingId (String bookingId) {
			this.bookingId = bookingId;
		}
		
		public String getSlotId () {
			return slotId;
		}
		
		public void setSlotId (String slotId) {
			this.slotId = slotId;
		}
		
		public String getClientId () {
			return clientId;
		}
		
		public void setClientId (String clientId) {
			this.clientId = clientId;
		}
		
		public String getBookedAt () {
			return bookedAt;
		}
		
		public void setBookedAt (String bookedAt) {
			this.bookedAt = bookedAt;
		}
		
		public int getBookedPrice () {
			return bookedPrice;
		}
		
		public void setBookedPrice (int bookedPrice) {
			this.bookedPrice = bookedPrice;
		}
		
		public String getStatus () {
			return status;
		}
		
		public void setStatus (String status) {
			this.status = status;
		}
		
		public String getCancelledAt () {
			return cancelledAt;
		}
		
		public void setCancelledAt (String cancelledAt) {
			this.cancelledAt = cancelledAt;
		}
		
		public Boolean getCancelledWithinFreeWindow () {
			return cancelledWithinFreeWindow;
		}
		
		public void setCancelledWithinFreeWindow (Boolean cancelledWithinFreeWindow) {
			this.cancelledWithinFreeWindow = cancelledWithinFreeWindow;
		}
		
	}
	
	public static class TimeSlot {
		private String slotId;
		private String psychologistId;
		private String specializationId;
		private String startTime;
		private int durationMinutes;
		private String type;
		private int price;
		
		public String getSlotId () {
			return slotId;
		}
		
		public void setSlotId (String slotId) {
			this.slotId = slotId;
		}
		
		public String getPsychologistId () {
			return psychologistId;
		}
		
		public void setPsychologistId (String psychologistId) {
			this.psychologistId = psychologistId;
		}
		
		public String getSpecializationId () {
			return specializationId;
		}
		
		public void setSpecializationId (String specializationId) {
			this.specializationId = specializationId;
		}
		
		public String getStartTime () {
			return startTime;
		}
		
		public void setStartTime (String startTime) {
			this.startTime = startTime;
		}
		
		public int getDurationMinutes () {
			return durationMinutes;
		}
		
		public void setDurationMinutes (int durationMinutes) {
			this.durationMinutes = durationMinutes;
		}
		
		public String getType () {
			return type;
		}
		
		public void setType (String type) {
			this.type = type;
		}
		
		public int getPrice () {
			return price;
		}
		
		public void setPrice (int price) {
			this.price = price;
		}
	}
	
	public static class Client {
		private String clientId;
		private String name;
		private String email;
		private String phone;
		
		public String getClientId () {
			return clientId;
		}
		
		public void setClientId (String clientId) {
			this.clientId = clientId;
		}
		
		public String getName () {
			return name;
		}
		
		public void setName (String name) {
			this.name = name;
		}
		
		public String getEmail () {
			return email;
		}
		
		public void setEmail (String email) {
			this.email = email;
		}
		
		public String getPhone () {
			return phone;
		}
		
		public void setPhone (String phone) {
			this.phone = phone;
		}
	}
	
	public static class Psychologist {
		private String psychologistId;
		private String name;
		private String email;
		private String phone;
		private List<String> specializationIds;
		private boolean active;
		
		public String getPsychologistId () {
			return psychologistId;
		}
		
		public void setPsychologistId (String psychologistId) {
			this.psychologistId = psychologistId;
		}
		
		public String getName () {
			return name;
		}
		
		public void setName (String name) {
			this.name = name;
		}
		
		public String getEmail () {
			return email;
		}
		
		public void setEmail (String email) {
			this.email = email;
		}
		
		public String getPhone () {
			return phone;
		}
		
		public void setPhone (String phone) {
			this.phone = phone;
		}
		
		public List<String> getSpecializationIds () {
			return specializationIds;
		}
		
		public void setSpecializationIds (List<String> specializationIds) {
			this.specializationIds = specializationIds;
		}
		
		public boolean isActive () {
			return active;
		}
		
		public void setActive (boolean active) {
			this.active = active;
		}
	}
	
	public static class Specialization {
		private String specId;
		private String name;
		private String description;
		private boolean active;
		
		public String getSpecId () {
			return specId;
		}
		
		public void setSpecId (String specId) {
			this.specId = specId;
		}
		
		public String getName () {
			return name;
		}
		
		public void setName (String name) {
			this.name = name;
		}
		
		public String getDescription () {
			return description;
		}
		
		public void setDescription (String description) {
			this.description = description;
		}
		
		public boolean isActive () {
			return active;
		}
		
		public void setActive (boolean active) {
			this.active = active;
		}
	}
	
}
