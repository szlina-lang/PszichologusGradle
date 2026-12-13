package stress;

import models.Client;
import models.Psychologist;
import models.Specialization;
import models.WaitingListItem;
import org.junit.jupiter.api.BeforeEach;
import repository.ClientRepository;
import repository.DataSaver;
import service.PsychologistService;
import service.SpecializationService;

import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import service.WaitingListService;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class PerfTest {
	PsychologistService psychologistService = new PsychologistService ();
	SpecializationService specializationService = new SpecializationService ();
	DataSaver dataSaver = new DataSaver ();
	WaitingListService waitingListService = new WaitingListService ();
	Client client;
	ClientRepository clientRepository = ClientRepository.getInstance ();
	
	//Psychologist creation
	@Test
	public void pCreationTest() throws FileNotFoundException {
		long startTimeFull = System.currentTimeMillis ();
		dataSaver.load ();
		List<Specialization> specializations = specializationService.getSpecializations ();
		long startTimeP = System.currentTimeMillis ();
		int i;
		for (i = 0; i < 30000; i++) {
			psychologistService.createPsychologist ("psychologist" + i, "123456789", "p" + i + "@moclicinc.hu", specializations);
		}
		long endTimeP = System.currentTimeMillis ();
		long elteltIdoP = endTimeP - startTimeP;
		System.out.println (elteltIdoP);
		
		LocalDate startDate = LocalDate.now ().plusDays (20);
		LocalDate endDate = LocalDate.now ().plusDays (31);
		client = clientRepository.getClientList ().get (0);
		
		List<Psychologist> psychologists =psychologistService.listAllPsychologist ();
		long startTimeWL = System.currentTimeMillis ();
		
		for (int j =0; j <300; j++){
			Psychologist psychologist = psychologists.get (j+100);
			waitingListService.jelentkezik (client, startDate, endDate,psychologist,null);
		}
		long endTimeWL = System.currentTimeMillis ();
		long elteltIdoWL = endTimeWL - startTimeWL;
		System.out.println (elteltIdoWL);
		
		String keresendoId = psychologists.getLast ().getPsychologistId ();
		
		long startSearchTime = System.currentTimeMillis ();
		for (Psychologist psychologist: psychologists){
			System.out.println (psychologist.getPsychologistId ());
		}
		psychologistService.searchPsychologistById (keresendoId);
		
		long endSearchTime = System.currentTimeMillis ();
		long elteltIdoSearch = endSearchTime - startSearchTime;
		System.out.println (elteltIdoSearch);
		
		long endFull = System.currentTimeMillis ();
		long elteltFull = endFull -startTimeFull;
		System.out.println (elteltFull);
		
		assertTrue (elteltIdoP <= 1500);
		assertTrue (elteltIdoWL <=200);
		assertTrue (elteltIdoSearch <=2000);
		assertTrue (elteltFull <=2000);
	}
	
	
}