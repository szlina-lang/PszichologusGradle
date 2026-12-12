package service;

import models.Psychologist;
import models.Specialization;
import repository.PsychologistRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PsychologistService {
	public PsychologistRepository psychologistRepository = PsychologistRepository.getInstance ();
	public UserService userService = new UserService ();
	
	public Psychologist createPsychologist( String name, String phone, String email, List<Specialization> specializations){
		String psychologistId = "PSY" + UUID.randomUUID ();
		Psychologist p = new Psychologist (psychologistId, name, phone, email, new ArrayList<> (specializations));
		psychologistRepository.add(p);
		String initialUsername = String.valueOf (UUID.randomUUID ());
		userService.createPsychologistUser (p, initialUsername);
		
		System.out.println ("Initial username: "+ initialUsername);
		return p;
	}
	
	public List<Psychologist> listAllPsychologist (){
		return psychologistRepository.getAllPsychologist ();
	}
	public void modifyPsychologistName(Psychologist p, String name){
		if (name != null){
			p.setName (name);
		}
	}
	
	public void modifyPsychologistEmail(Psychologist p, String email){
		p.setEmail (email);
	}
	
	public void modifyPsychologistPhone(Psychologist p, String phone){
		if (phone != null){
			p.setPhone (phone);
		}
	}
	public Psychologist searchPsychologistById(String id){
		return psychologistRepository.getPsychologistById (id);
	}
	
	public void addPsychologistSpecialization(Psychologist p, Specialization specialization){
		if (p.getPsychologistSpecializations ().contains (specialization)){
			throw new IllegalArgumentException ("This psychologist already has this specialization");
		}
		p.getPsychologistSpecializations ().add (specialization);
	}
	public void removePsychologistSpecialization (Psychologist p, Specialization specialization){
		if (!p.getPsychologistSpecializations ().contains (specialization)){
			throw new IllegalArgumentException ("You cannot remove a specialization that the psychologist doesn't even have!");
		}
		long psychologistSpecs = p.getPsychologistSpecializations ().stream ().filter (Specialization::isActive).count ();
		
		if (psychologistSpecs<=1 && specialization.isActive ()){
			throw new IllegalStateException ("A psychologist need to have at least one active specialization!");
		}
		p.getPsychologistSpecializations ().remove (specialization);
	}
	
	
	public void inactivatePsychologist(Psychologist p){
		p.setActive (false);
	}
	
	public Psychologist searchPsychologistByUsername(String username){
		return psychologistRepository.searchPsychologistByUserName (username);
	}
}
