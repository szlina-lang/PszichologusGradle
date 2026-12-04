package repository;

import models.Psychologist;
import models.Specialization;
import models.TimeSlot;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class SpecializationRepository {
	public SpecializationRepository () {
	}
	
	private static final SpecializationRepository instance = new SpecializationRepository ();
	
	public static SpecializationRepository getInstance () {
		return instance;
	}
	
	List<Specialization> specList = new ArrayList<> ();
	
	public void add (Specialization newSpec) {
		specList.add (newSpec);
	}
	
	public  List<Specialization> list () {
		return specList.stream ().toList ();
	}
	
	public List<Specialization> getActiveSpecializations () {
		return specList.stream ().filter (Specialization::isActive).toList ();
	}
	public Specialization getSpecializationById (String specializationId) {
		try {
			return specList.stream ().filter (s -> specializationId.equals ( s.getSpecId ())).findFirst ().get ();
		} catch (NoSuchElementException e) {
			throw new IllegalArgumentException ("There wasn't any match found for this id: " + specializationId, e);
		}
	}
	
}
