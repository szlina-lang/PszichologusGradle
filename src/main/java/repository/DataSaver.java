package repository;

import java.io.*;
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
		List<Psychologist> psychologists = loadPsychologists(data, (ArrayList<Specialization>) specializations);
		
		for (Psychologist psychologist : psychologists) {
			
			System.out.println(psychologist.getPsychologistId());
			System.out.println(psychologist.getPsycholigistName());
			
			for (Specialization spec : psychologist.getPsychologistSpecializations()) {
				System.out.println(" - " + spec.getName());
			}
		}
		List<Client> clients = loadClients (data);
		
		for (Client client: clients){
			System.out.println (client);
		}
		
		List<TimeSlot> timeSlots = loadTimeSlots (data,psychologist , specializations);
		
		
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
			throw new IllegalArgumentException ("Specialization was not found: " + specId, e);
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
	
	private List<Client> loadClients(RootObject data){
		List<Client> clients= new ArrayList<> ();
		
		for (RootObject.Client client: data.getClients ()){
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
			throw new IllegalArgumentException ("Specialization was not found: " + pId, e);
		}
	}
	private List<TimeSlot> loadTimeSlots (RootObject data, ArrayList<Specialization> specList, ArrayList<Psychologist> psychologists){
		List<TimeSlot> timeSlots = new ArrayList<> ();
		
		for (RootObject.TimeSlot timeSlot: data.getTimeSlots ()){
			
			Specialization spec = searchSpecialization (timeSlot.getSlotId (), specList);
			Psychologist p =searchPsychologist (timeSlot.getPsychologistId (),psychologists);
			
			LocalDateTime start = LocalDateTime.parse (timeSlot.getStartTime ());
			int duration = Math.toIntExact (timeSlot.getDurationMinutes ());
			ConsultationType type = ConsultationType.valueOf (timeSlot.getType ());
			
			TimeSlot newTimeSlot = new TimeSlot (timeSlot.getSlotId (), p.getPsychologistId (),spec,start, duration,type, (int) timeSlot.getPrice ());
			timeSlots.add (newTimeSlot);
		}
		return timeSlots;
	}
	
}