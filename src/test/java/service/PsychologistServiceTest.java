package service;

import models.Psychologist;
import models.Specialization;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.PsychologistRepository;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PsychologistServiceTest {
	public Psychologist psychologist;
	public Specialization specialization;
	public PsychologistRepository psychologistRepository = PsychologistRepository.getInstance ();
	public PsychologistService psychologistService = new PsychologistService ();
	
	@BeforeEach
	void setUp () {
		specialization = new Specialization ("SPEC03", "Your random spec", "Your description to this spec");
		List<Specialization> specializations = new ArrayList<> ();
		specializations.add (specialization);
		psychologist = new Psychologist ("PSY03", "Your randm name", "idk@gmail.com", "+36xxxxxxxx", (ArrayList<Specialization>) specializations);
		psychologistRepository.add (psychologist);
	}
	
	@Test
	void removePsychologistSpecialization () {
		assertThrows (IllegalStateException.class, ()->{psychologistService.removePsychologistSpecialization (psychologist,specialization);});
	}
}