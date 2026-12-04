package service;

import models.*;
import repository.TimeSlotRepository;
import repository.WaitingListRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class WaitingListService {
	public WaitingListRepository waitingListRepository;
	//public WaitingListItem waitingListItem;
	public TimeSlotRepository timeSlotRepository;
	//public TimeSlot timeSlot;
	
	
	public void torol (WaitingListItem wl) {
		waitingListRepository.remove (wl);
	}
	
	
	public List<WaitingListItem> sortWLItemsByCreation (List<WaitingListItem> waitingListItems) {
		return waitingListItems.stream ()
				.sorted (Comparator.comparing (WaitingListItem::getCreatedAt)).toList ();
	}
	
	public List<WaitingListItem> getSortedMatchingWLItems (TimeSlot timeSlot) {
		return sortWLItemsByCreation (waitingListRepository.searchWLByMatchingTimeSlots (timeSlot));
	}
	
	public boolean eligableToWaitingList (WaitingListItem wl) {
		return true;
	}
	
	public List<WaitingListItem> getWaitingListJelentkezesByClient (Client client) {
		return waitingListRepository.searchWLByClient (client);
	}
	
	
	public WaitingListItem jelentkezik (Client client, LocalDate start, LocalDate end, Psychologist psychologist, Specialization specialization) {
		
		if (psychologist == null && specialization == null){
			throw new IllegalArgumentException ("Please select at least one psychologist or specialization");
		}
		
		String waitId = "WAIT" + UUID.randomUUID ();
		WaitingListItem newWaitingListEntry = new WaitingListItem (waitId, client, psychologist, specialization, start, end, LocalDateTime.now (), WaitingListActivity.active);
		
		if (newWaitingListEntry.isPsychologistSet () && waitingListRepository.vanMarActiveWL (client, psychologist)) {
			newWaitingListEntry.setStatus (WaitingListActivity.inactive);
			throw new IllegalStateException ("You're already in the Waiting List queue for this Psychologist");
		}
		waitingListRepository.add (newWaitingListEntry);
		
		return newWaitingListEntry;
	}
	
	
}
