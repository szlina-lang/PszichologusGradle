package repository;

import models.Specialization;
import models.TimeSlot;

import java.util.ArrayList;
import java.util.List;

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
	public String generateSpecializationIdUponSlotCreation () {
		int i = 0;
		String slotId = "SPEC0" + i + "C";
		i++;
		return slotId;
	}
}
