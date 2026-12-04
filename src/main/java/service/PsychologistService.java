package service;

import models.Psychologist;
import models.Specialization;
import repository.PsychologistRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PsychologistService {
	public PsychologistRepository psychologistRepository = PsychologistRepository.getInstance ();
	
	public Psychologist createPsychologist( String name, String phone, String email, List<Specialization> specializations){
		String psychologistId = "PSY" + UUID.randomUUID ();
		Psychologist p = new Psychologist (psychologistId, name, phone, email, (ArrayList<Specialization>) specializations);
		psychologistRepository.add(p);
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
	
	public void setPsychologistSpecialization(Psychologist p, List<Specialization> specializations){
		if (!p.hasActiveSpecialization ()){
			throw new IllegalStateException ("A psychologist have to has at least one specialization, you cannot remove all.");
		}
		p.setPSpecializations ((ArrayList<Specialization>) specializations);
		
	}
	
	public void inactivatePsychologist(Psychologist p){
		p.setActive (false);
	}
	
	public Psychologist searchPsychologistByUsername(String username){
		return psychologistRepository.searchPsychologistByUserName (username);
	}
}
