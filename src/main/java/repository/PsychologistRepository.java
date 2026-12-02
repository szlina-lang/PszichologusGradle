package repository;

import models.Psychologist;
import models.TimeSlot;
import models.User;

import java.util.ArrayList;
import java.util.List;

public class PsychologistRepository {
	protected PsychologistRepository () {
	}
	
	private static final PsychologistRepository instance = new PsychologistRepository ();
	
	public static PsychologistRepository getInstance () {
		return instance;
	}
	
	List<Psychologist> psychologistList = new ArrayList<> ();
	
	public void add (Psychologist psychologist) {
		psychologistList.add (psychologist);
	}
	
	public List<Psychologist> getActivePsychologists () {
		return psychologistList.stream ().filter (Psychologist::isActive).toList ();
	}
	
	public List<Psychologist> getAllPsychologist () {
		return psychologistList;
	}
	
	public Psychologist searchPsychologistByUserName(String username) {
		for (Psychologist psychologist: psychologistList){
			if (psychologist.getUser ().getUsername ().equalsIgnoreCase (username)){
				return psychologist;
			}
		}
		return null;
	}
	
	public Psychologist getById (String psychologistId) {
		return psychologistList.stream ().filter (p -> psychologistId.equals ( p.getId())).toList ().getFirst ();
	}
}
