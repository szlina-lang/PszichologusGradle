package service;

import models.Client;
import models.Psychologist;
import models.Specialization;
import models.WaitingListItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.PsychologistRepository;
import repository.WaitingListRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WaitingListServiceTest {
	public Psychologist psychologist;
	public Specialization specialization;
	public PsychologistRepository psychologistRepository = PsychologistRepository.getInstance ();
	WaitingListService waitingListService = new WaitingListService ();
	public WaitingListRepository waitingListRepository = WaitingListRepository.getInstance ();
	Client client;
	
	@BeforeEach
	void setUp () {
		specialization = new Specialization ("SPEC03", "Your random spec", "Your description to this spec");
		List<Specialization> specializations = new ArrayList<> ();
		specializations.add (specialization);
		psychologist = new Psychologist ("PSY03", "Your randm name", "idk@gmail.com", "+36xxxxxxxx", (ArrayList<Specialization>) specializations);
		psychologistRepository.add (psychologist);
		client = new Client ("Your random id","Your random name","idk@idk.com", null);
	}
	
	@Test
	void jelentkezniEgyPsychologisthozKetszer(){
		LocalDate startDate1 = LocalDate.of (2027,1,12);
		LocalDate startDate2 = LocalDate.of (2027,2,1);
		LocalDate endDate = LocalDate.of (2027,2,14);
		
		WaitingListItem newWaitingListEntry = waitingListService.jelentkezik (client, startDate1,endDate,psychologist,null);
		waitingListRepository.add (newWaitingListEntry);
		
		assertThrows (IllegalStateException.class, ()->{waitingListService.jelentkezik (client,startDate2,endDate,psychologist,null);});
	}
}
