package repository;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import com.google.gson.Gson;
import com.google.gson.JsonDeserializer;
import com.google.gson.stream.JsonReader;
import models.*;

import java.nio.charset.StandardCharsets;

public class DataSaver {
	
	private RootObject readJson () throws FileNotFoundException {
		
		Gson gson = new Gson ();
		
		String filename = "src/main/resources/PsychologistData.json";
		
		try (JsonReader reader = new JsonReader (new FileReader (filename, StandardCharsets.UTF_8))) {
			
			return gson.fromJson (reader, RootObject.class);
		} catch (IOException e) {
			throw new IllegalStateException ("Data loading was unsuccessful!", e);
		}
		
	}
	
	
	public void load () throws FileNotFoundException {
		RootObject data = readJson ();
		
		
		//region loading
		List<Specialization> specializations = loadSpecializations (data);
		List<Psychologist> psychologists = loadPsychologists (data, specializations);
		List<Client> clients = loadClients (data);
		List<TimeSlot> timeSlots = loadTimeSlots (data, psychologists, specializations);
		List<Booking> bookings = loadBookings (data, timeSlots, clients);
		List<WaitingListItem> waitingListItems = loadWaitingListItem (data, clients, psychologists, specializations);
		//endregion
		
		//region repo
		SpecializationRepository specializationRepository = SpecializationRepository.getInstance ();
		for (Specialization specialization: specializations){
			specializationRepository.add (specialization);
		}
		PsychologistRepository psychologistRepository = PsychologistRepository.getInstance ();
		for (Psychologist psychologist : psychologists){
			psychologistRepository.add (psychologist);
		}
		ClientRepository clientRepository = ClientRepository.getInstance ();
		for (Client client : clients){
			clientRepository.add (client);
		}
		TimeSlotRepository timeSlotRepository = TimeSlotRepository.getInstance ();
		for (TimeSlot timeSlot : timeSlots){
			timeSlotRepository.add (timeSlot);
		}
		BookingRepository bookingRepository = BookingRepository.getInstance ();
		for (Booking booking : bookings){
			bookingRepository.add (booking);
		}
		WaitingListRepository waitingListRepository = WaitingListRepository.getInstance ();
		for (WaitingListItem waitingListItem : waitingListItems){
			waitingListRepository.add (waitingListItem);
		}
		//endregion
		
		System.out.println ("Data from JSON was successfully loaded!");
		
	}
	
	private List<Specialization> loadSpecializations (RootObject data) {
		
		List<Specialization> specializations = new ArrayList<> ();
		
		for (RootObject.Specialization spec : data.getSpecializations ()) {
			
			Specialization newSpecialization = new Specialization (spec.getSpecId (), spec.getName (), spec.getDescription ());
			newSpecialization.setActive (spec.isActive ());
			specializations.add (newSpecialization);
		}
		return specializations;
	}
	
	private Specialization searchSpecialization (String specId, List<Specialization> specializations) {
		try {
			return specializations.stream ()
					.filter (specialization -> specialization.getSpecId ().equalsIgnoreCase (specId)).findFirst ().get ();
		} catch (NoSuchElementException e) {
			throw new IllegalArgumentException (specId + " Specialization was not found.", e);
		}
	}
	
	private List<Psychologist> loadPsychologists (RootObject data, List<Specialization> specializations) {
		
		ArrayList<Psychologist> psychologists = new ArrayList<> ();
		
		for (RootObject.Psychologist p : data.getPsychologists ()) {
			
			ArrayList<Specialization> psychologistSpecializations = new ArrayList<> ();
			
			for (String specId : p.getSpecializationIds ()) {
				
				Specialization spec = searchSpecialization (specId, specializations);
				psychologistSpecializations.add (spec);
			}
			
			Psychologist newPsychologist = new Psychologist (p.getPsychologistId (), p.getName (), p.getEmail (), p.getPhone (), psychologistSpecializations);
			newPsychologist.setActive (p.isActive ());
			psychologists.add (newPsychologist);
			
		}
		return psychologists;
	}
	
	private List<Client> loadClients (RootObject data) {
		List<Client> clients = new ArrayList<> ();
		
		for (RootObject.Client client : data.getClients ()) {
			Client newClient = new Client (client.getClientId (), client.getName (), client.getEmail (), client.getPhone ());
			clients.add (newClient);
		}
		
		return clients;
	}
	
	private Psychologist searchPsychologist (String pId, List<Psychologist> psychologists) {
		try {
			return psychologists.stream ()
					.filter (p -> p.getPsychologistId ().equalsIgnoreCase (pId)).findFirst ().get ();
		} catch (NoSuchElementException e) {
			throw new IllegalArgumentException (pId + " Psychologist was not found.", e);
		}
	}
	
	private List<TimeSlot> loadTimeSlots (RootObject data, List<Psychologist> psychologists, List<Specialization> specList) {
		List<TimeSlot> timeSlots = new ArrayList<> ();
		
		for (RootObject.TimeSlot timeSlot : data.getTimeSlots ()) {
			
			Specialization spec = searchSpecialization (timeSlot.getSpecializationId (), specList);
			Psychologist p = searchPsychologist (timeSlot.getPsychologistId (), psychologists);
			
			if (!p.getPsychologistSpecializations().contains(spec)) {
				throw new IllegalArgumentException(
						"Specialization does not belong to the psychologist!"
				);
			}
			
			LocalDateTime start = LocalDateTime.parse (timeSlot.getStartTime ());
			int duration = Math.toIntExact (timeSlot.getDurationMinutes ());
			ConsultationType type = ConsultationType.valueOf (timeSlot.getType ());
			
			TimeSlot newTimeSlot = new TimeSlot (timeSlot.getSlotId (), p, spec, start, duration, type, (int) timeSlot.getPrice ());
			timeSlots.add (newTimeSlot);
		}
		return timeSlots;
	}
	
	private TimeSlot searchTimeSlot (String slotId, List<TimeSlot> timeSlots) {
		try {
			return timeSlots.stream ().filter (timeSlot -> timeSlot.getSlotId ().equalsIgnoreCase (slotId)).findFirst ().get ();
		} catch (NoSuchElementException e) {
			throw new IllegalArgumentException (slotId + " Time slot was not found.", e);
		}
	}
	
	private Client searchClient (String cId, List<Client> clients) {
		try {
			return clients.stream ().filter (client -> client.getClientId ().equalsIgnoreCase (cId)).findFirst ().get ();
		} catch (NoSuchElementException e) {
			throw new IllegalArgumentException (cId + " Client was not found.", e);
		}
	}
	
	private List<Booking> loadBookings (RootObject data, List<TimeSlot> timeSlots, List<Client> clients) {
		List<Booking> bookings = new ArrayList<> ();
		
		for (RootObject.Booking booking : data.getBookings ()) {
			TimeSlot timeSlot = searchTimeSlot (booking.getSlotId (), timeSlots);
			Client client = searchClient (booking.getClientId (), clients);
			LocalDateTime bookedAt = LocalDateTime.parse (booking.getBookedAt ());
			int bookedPrice = Math.toIntExact (booking.getBookedPrice ());
			BookingStatus type = BookingStatus.valueOf (booking.getStatus ());
			LocalDateTime cancelledAt = null;
			if (booking.getCancelledAt () != null) {
				cancelledAt = LocalDateTime.parse (booking.getCancelledAt ());
			}
			Boolean freeWindow = booking.getCancelledWithinFreeWindow ();
			
			Booking newBooking = new Booking (booking.getBookingId (), timeSlot, client, bookedAt, bookedPrice, type, cancelledAt, freeWindow);
			bookings.add (newBooking);
		}
		return bookings;
	}
	
	private List<WaitingListItem> loadWaitingListItem (RootObject data, List<Client> clients, List<Psychologist> psychologists, List<Specialization> specializations) {
		List<WaitingListItem> waitingListItems = new ArrayList<> ();
		
		for (RootObject.WaitingListItem waitingListItem : data.getWaitingList ()) {
			
			String id = waitingListItem.getWaitId ();
			Client client = searchClient (waitingListItem.getClientId (), clients);
			Specialization spec = null;
			if (waitingListItem.getSpecializationId () != null) {
				searchSpecialization (waitingListItem.getSpecializationId (), specializations);
			}
			
			Psychologist p = null;
			if (waitingListItem.getPsychologistId ()!=null){
				p = searchPsychologist (waitingListItem.getPsychologistId (), psychologists);
			}
			
			LocalDate start = LocalDate.parse (waitingListItem.getPreferredStartDate ());
			LocalDate end = LocalDate.parse (waitingListItem.getPreferredEndDate ());
			LocalDateTime created = LocalDateTime.parse (waitingListItem.getCreatedAt ());
			WaitingListActivity status = WaitingListActivity.valueOf (waitingListItem.getStatus ());
			
			WaitingListItem newWaitingListItem = new WaitingListItem (id, client, p, spec, start, end, created, status);
			
			if (p == null && spec == null) {
				throw new IllegalArgumentException("Invalid waiting list entry!");
			}
			
			if (start.isAfter(end)) {
				throw new IllegalArgumentException("Invalid date interval!");
			}
			waitingListItems.add (newWaitingListItem);
		}
		return waitingListItems;
	}
}