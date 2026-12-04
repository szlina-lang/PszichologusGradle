package service;

import models.Specialization;
import repository.SpecializationRepository;

import java.util.List;
import java.util.UUID;

public class SpecializationService {
	public SpecializationRepository specializationRepository = new SpecializationRepository ();
	
	public Specialization createSpecialization(String name, String description){
		String specId = specializationRepository.generateSpecializationIdUponSlotCreation ();
		Specialization newSpec = new Specialization ( specId, name, description);
		specializationRepository.add(newSpec);
		return newSpec;
	}
	
	public List<Specialization> getSpecializations(){
		return specializationRepository.list ();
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
