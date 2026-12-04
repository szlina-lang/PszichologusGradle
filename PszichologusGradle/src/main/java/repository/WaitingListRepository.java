package repository;

import models.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WaitingListRepository {
	public WaitingListRepository () {
	}
	
	private static final WaitingListRepository instance = new WaitingListRepository ();
	
	public static WaitingListRepository getInstance () {
		return instance;
	}
	
	
	List<WaitingListItem> wLList = new ArrayList<> ();
	
	public void add (WaitingListItem newWaiting) {
		wLList.add (newWaiting);
	}
	
	
	public List<WaitingListItem> list () {
		return wLList;
	}
	
	public void remove (WaitingListItem waitingListItem) {
		wLList.remove (waitingListItem);
	}
	
	public List<WaitingListItem> searchWLByClient (Client client) {
		return wLList.stream ().filter (waitingListItem -> waitingListItem.getClient ().equals (client)).toList ();
	}
	
	
	public List<WaitingListItem> getActiveWaitingList () {
		return wLList.stream ().filter (wl -> wl.getStatus ().equals (WaitingListActivity.active)).toList ();
	}
	
	public boolean vanMarActiveWL (Client c, Psychologist p) {
		return getActiveWaitingList ().stream ().anyMatch
				(wl -> wl.getClient ().equals (c) && wl.getPsychologist ().equals (p));
	}
	
	public List<WaitingListItem> searchWLByMatchingTimeSlots (TimeSlot timeSlot) {
		LocalDate timeSlotDay = timeSlot.getStartTime ().toLocalDate ();
		
		return getActiveWaitingList ().stream ()
				.filter (searched -> searched.getPsychologist ().getPsychologistId ().equals (timeSlot.getPsychologist ().getPsychologistId ())
						|| searched.getPsychologist () == null)
				.filter (searched -> searched.getSpecialization ().equals (timeSlot.getSpecialization ())
						|| searched.getSpecialization () == null)
				.filter (searched -> !timeSlotDay.isBefore (searched.getPreferredStartDate ())
						&& !timeSlotDay.isAfter (searched.getPreferredEndDate ()))
				.toList ();
	}
	
	
}
