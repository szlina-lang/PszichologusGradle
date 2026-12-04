package repository;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonDeserializer;
import com.google.gson.stream.JsonReader;
import models.*;

import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;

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
		
		List<Specialization> specializations = loadSpecializations (data);
		
		for (Specialization spec : specializations) {
			System.out.println (spec.getSpecId ());
			System.out.println (spec.getName ());
			System.out.println (spec.getDescription ());
			System.out.println (spec.isActive ());
		}
		List<Psychologist> psychologists = loadPsychologists (data, (ArrayList<Specialization>) specializations);
		
		for (Psychologist psychologist : psychologists) {
			
			System.out.println (psychologist.getPsychologistId ());
			System.out.println (psychologist.getPsycholigistName ());
			
			for (Specialization spec : psychologist.getPsychologistSpecializations ()) {
				System.out.println (" - " + spec.getName ());
			}
		}
		List<Client> clients = loadClients (data);
		
		for (Client client : clients) {
			System.out.println (client);
		}
		
		List<TimeSlot> timeSlots = loadTimeSlots (data, (ArrayList<Psychologist>) psychologists, (ArrayList<Specialization>) specializations);
		List<Booking> bookings = loadBookings (data, (ArrayList<TimeSlot>) timeSlots,(ArrayList<Client>)clients);
		List<WaitingListItem> waitingListItems = loadWaitingListItem (data,(ArrayList<Client>)clients, (ArrayList<Psychologist>) psychologists,(ArrayList<Specialization>) specializations );
		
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
	
	private Specialization searchSpecialization (String specId, ArrayList<Specialization> specializations) {
		try {
			return specializations.stream ()
					.filter (specialization -> specialization.getSpecId ().equalsIgnoreCase (specId)).findFirst ().get ();
		} catch (NoSuchElementException e) {
			throw new IllegalArgumentException (specId + " Specialization was not found.", e);
		}
	}
	
	private List<Psychologist> loadPsychologists (RootObject data, ArrayList<Specialization> specializations) {
		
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
	
	private Psychologist searchPsychologist (String pId, ArrayList<Psychologist> psychologists) {
		try {
			return psychologists.stream ()
					.filter (p -> p.getPsychologistId ().equalsIgnoreCase (pId)).findFirst ().get ();
		} catch (NoSuchElementException e) {
			throw new IllegalArgumentException (pId + " Psychologist was not found.", e);
		}
	}
	
	private List<TimeSlot> loadTimeSlots (RootObject data, ArrayList<Psychologist> psychologists, ArrayList<Specialization> specList) {
		List<TimeSlot> timeSlots = new ArrayList<> ();
		
		for (RootObject.TimeSlot timeSlot : data.getTimeSlots ()) {
			
			Specialization spec = searchSpecialization (timeSlot.getSlotId (), specList);
			Psychologist p = searchPsychologist (timeSlot.getPsychologistId (), psychologists);
			
			LocalDateTime start = LocalDateTime.parse (timeSlot.getStartTime ());
			int duration = Math.toIntExact (timeSlot.getDurationMinutes ());
			ConsultationType type = ConsultationType.valueOf (timeSlot.getType ());
			
			TimeSlot newTimeSlot = new TimeSlot (timeSlot.getSlotId (), p, spec, start, duration, type, (int) timeSlot.getPrice ());
			timeSlots.add (newTimeSlot);
		}
		return timeSlots;
	}
	
	private TimeSlot searchTimeSlot (String slotId, ArrayList<TimeSlot> timeSlots) {
		try {
			return timeSlots.stream ().filter (timeSlot -> timeSlot.getSlotId ().equalsIgnoreCase (slotId)).findFirst ().get ();
		} catch (NoSuchElementException e) {
			throw new IllegalArgumentException (slotId + " Time slot was not found.", e);
		}
	}
	
	private Client searchClient (String cId, ArrayList<Client> clients) {
		try {
			return clients.stream ().filter (client -> client.getClientId ().equalsIgnoreCase (cId)).findFirst ().get ();
		}
		catch (NoSuchElementException e){
			throw new IllegalArgumentException (cId + " Client was not found.", e);
		}
	}
	private List<Booking> loadBookings (RootObject data, ArrayList<TimeSlot> timeSlots, ArrayList<Client>clients){
		List<Booking> bookings = new ArrayList<> ();
		
		for (RootObject.Booking booking: data.getBookings ()){
			  TimeSlot timeSlot = searchTimeSlot (booking.getSlotId (), timeSlots);
			  Client client = searchClient (booking.getClientId (), clients);
			  LocalDateTime bookedAt = LocalDateTime.parse (booking.getBookedAt ());
			  int bookedPrice = Math.toIntExact (booking.getBookedPrice ());
			  BookingStatus type = BookingStatus.valueOf (booking.getStatus ());
			  LocalDateTime cancelledAt = booking.getCancelledAt ();
			  Boolean freeWindow = booking.getCancelledWithinFreeWindow ();
			  
			  Booking newBooking = new Booking (booking.getBookingId (), timeSlot, client, bookedAt, bookedPrice, type, cancelledAt, freeWindow);
			  bookings.add (newBooking);
		}
		return bookings;
	}
	private List<WaitingListItem> loadWaitingListItem (RootObject data,ArrayList<Client> clients, ArrayList<Psychologist> psychologists, ArrayList<Specialization> specializations){
		List<WaitingListItem> waitingListItems = new ArrayList<> ();
		
		for (RootObject.WaitingListItem waitingListItem : data.getWaitingList ()){
			
			String id = waitingListItem.getWaitId ();
			Client client = searchClient (waitingListItem.getClientId (), clients);
			Specialization spec = searchSpecialization (waitingListItem.getSpecializationId (), specializations);
			Psychologist p = searchPsychologist (waitingListItem.getPsychologistId (), psychologists);
			LocalDate start = LocalDate.parse (waitingListItem.getPreferredStartDate ());
			LocalDate end = LocalDate.parse (waitingListItem.getPreferredEndDate ());
			LocalDateTime created = LocalDateTime.parse (waitingListItem.getCreatedAt ());
			WaitingListActivity status = WaitingListActivity.valueOf (waitingListItem.getStatus ());
			
			WaitingListItem newWaitingListItem = new WaitingListItem (id,client, p, spec, start, end, created, status );
			waitingListItems.add (newWaitingListItem);
		}
		return waitingListItems;
	}
}