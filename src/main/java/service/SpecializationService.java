package service;

import models.Specialization;
import repository.SpecializationRepository;

import java.util.List;
import java.util.UUID;

public class SpecializationService {
	public SpecializationRepository specializationRepository = SpecializationRepository.getInstance ();
	
	public Specialization createSpecialization(String name, String description){
		String specId = "SPEC" + UUID.randomUUID ();
		Specialization newSpec = new Specialization ( specId, name, description);
		specializationRepository.add(newSpec);
		return newSpec;
	}
	
	public List<Specialization> getSpecializations(){
		return specializationRepository.list ();
	}
	
	public List<Specialization> getActiveSpecializations(){
		return specializationRepository.getActiveSpecializations ();
	}
	
	public void modifySpecName(Specialization specialization, String name){
		if (name != null){
			specialization.setName (name);
		}
	}
	
	public void modifySpecDescr(Specialization specialization, String description){
		if (description != null){
			specialization.setDescription (description);
		}
	}
	
	public void inactivateSpec(Specialization specialization){
		specialization.setActive (false);
	}
}
