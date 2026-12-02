package service;

import models.*;
import repository.TimeSlotRepository;
import repository.WaitingListRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class WaitingListService {
	public WaitingListRepository waitingListRepository;
	//public WaitingListItem waitingListItem;
	public TimeSlotRepository timeSlotRepository;
	//public TimeSlot timeSlot;
	
	
	public void torol (WaitingListItem wl) {
		waitingListRepository.remove (wl);
	}
	
	public List<WaitingListItem> sortActiveEntriesByCreation (List<WaitingListItem> searchMatch) {
		return searchMatch.stream ().sorted (Comparator.comparing (WaitingListItem::getCreatedAt)).toList ();
		//return getActiveWaitingList().stream().sorted(Comparator.comparing(WaitingListItem::getCreatedAt)).toList();
	}
	
	public List<WaitingListItem> sortFittingWLItemsByCreation (List<WaitingListItem> waitingListItems) {
		return waitingListItems.stream ()
				.sorted (Comparator.comparing (WaitingListItem::getCreatedAt)).toList ();
	}
	
	
	/*public void selectedPsychologist(Psychologist psychologist){
		waitingListItem.setPsychologist (psychologist);
	}
	
	public void selectedSpecialization(Specialization specialization){
		waitingListItem.setSpecialization (specialization);
	}   */
	
	public boolean eligableToWaitingList (WaitingListItem wl) {
		return true;
	}
	
	public List<WaitingListItem> getWaitingListJelentkezesByClient (Client client) {
		return waitingListRepository.searchWLByClient (client);
	}
	
	public WaitingListItem jelentkezik (Client client, LocalDate preferredStartDate, LocalDate preferredEndDate, LocalDateTime createdAt, Psychologist psychologist, Specialization specialization) {
		WaitingListItem newWaitingListEntry = new WaitingListItem (client, preferredStartDate, preferredEndDate, createdAt);
		
		if (newWaitingListEntry.isPsychologistSet () || newWaitingListEntry.isSpecializationSet ()) {
			newWaitingListEntry.setStatus (WaitingListActivity.active);
			if (newWaitingListEntry.isPsychologistSet () && waitingListRepository.vanMarActiveWL (client, psychologist)) {
				newWaitingListEntry.setStatus (WaitingListActivity.inactive);
				throw new IllegalStateException ("You already in the Waiting List queue for this Psychologist");
			}
			waitingListRepository.add (newWaitingListEntry);
		}
		return newWaitingListEntry;
	}
	
	
}
