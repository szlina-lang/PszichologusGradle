import com.google.gson.Gson;
import models.*;

import java.util.Scanner;

import repository.*;
import service.*;

import java.time.LocalDateTime;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.

public static void main (String[] args) throws FileNotFoundException {
	System.setOut (new PrintStream (System.out, true, StandardCharsets.UTF_8));
	//region JSON data loading
	DataSaver dataSaver = new DataSaver ();
	dataSaver.load ();
	//endregion
	//region user creation
	UserService userService = new UserService ();
	User pUser = userService.createPsychologistUser (PsychologistRepository.getInstance ().getPsychologistById ("PSY01"), "Ili1234");
	userService.createClientUser (ClientRepository.getInstance ().getClientById ("CLI01"), "hTomi5678");
	//endregion
	//region time slot creation
	TimeSlotService timeSlotService = new TimeSlotService ();
	TimeSlot ts1 = timeSlotService.createTimeSlot (PsychologistRepository.getInstance ().getPsychologistById ("PSY01"), SpecializationRepository.getInstance ().getSpecializationById ("SPEC01"), LocalDateTime.of (2027, 4, 12, 14, 0), 50, ConsultationType.personal, 18900);
	TimeSlot ts2 = timeSlotService.createTimeSlot (PsychologistRepository.getInstance ().getPsychologistById ("PSY01"), SpecializationRepository.getInstance ().getSpecializationById ("SPEC02"), LocalDateTime.of (2027, 5, 13, 15, 0), 50, ConsultationType.personal, 18900);
	//endregion
	//region service init
	Scanner input = new Scanner (System.in);
	PsychologistService psychologistService = new PsychologistService ();
	BookingManagerService bookingManagerService = new BookingManagerService ();
	bookingManagerService.foglal (ClientRepository.getInstance ().getClientById ("CLI01"), ts1);
	SpecializationService specializationService = new SpecializationService ();
	//region WaitingList Betoltes
	WaitingListService waitingListService = new WaitingListService ();
	try {
		WaitingListItem wl1 = waitingListService.jelentkezik (ClientRepository.getInstance ().getClientById ("CLI01"), LocalDate.of (2027, 4, 10), LocalDate.of (2027, 4, 20), null, specializationService.specializationRepository.getSpecializationById ("SPEC01"));
		WaitingListItem wl2 = waitingListService.jelentkezik (ClientRepository.getInstance ().getClientById ("CLI01"), LocalDate.of (2027, 4, 10), LocalDate.of (2027, 4, 20), null, specializationService.specializationRepository.getSpecializationById ("SPEC02"));
		WaitingListItem wl3 = waitingListService.jelentkezik (ClientRepository.getInstance ().getClientById ("CLI01"), LocalDate.of (2027, 4, 5), LocalDate.of (2027, 4, 7), null, specializationService.specializationRepository.getSpecializationById ("SPEC01"));
	} catch (IllegalStateException e) {
		System.out.println (e.getMessage ());
		return;
	}
	StatisticsService statisticsService = new StatisticsService ();
	//endregion
	
	System.out.println ("Welcome to Magic orb clinic!");
	//region user
	boolean fomenu = true;
	while (fomenu) {
		System.out.println ("Do you want to login as:");
		System.out.println ("1 - Admin");
		System.out.println ("2 - Psychologist");
		System.out.println ("3 - Client");
		System.out.println ("4 - Close Application");
		
		String szerepkor = input.nextLine ();
		switch (szerepkor) {
			case "1":
				adminMenu (input, psychologistService, specializationService, statisticsService, bookingManagerService, timeSlotService);
				break;
			case "2":
				psychologistMenu (input, psychologistService, timeSlotService, bookingManagerService, userService);
				break;
			case "3":
				clientMenu (input, bookingManagerService, timeSlotService, waitingListService, psychologistService, specializationService);
				break;
			case "4":
				System.out.println ("Goodbye!");
				fomenu = false;
				break;
			default:
				System.out.println ("Please choose form the numbers listed above!");
		}
	}
	//endregion user
}

//region Admin
private static void adminMenu (Scanner input, PsychologistService psychologistService, SpecializationService specializationService, StatisticsService statisticsService, BookingManagerService bookingManagerService, TimeSlotService timeSlotService) {
	boolean adminMenu = true;
	while (adminMenu) {
		System.out.println ("What would you like to do?");
		System.out.println ("1 - Psychologist Management");
		System.out.println ("2 - Specialization Management");
		System.out.println ("3 - Get statistics");
		System.out.println ("4 - Log out");
		
		String adminTev = input.nextLine ();
		switch (adminTev) {
			case "1":
				psychologistManagementMenu (input, psychologistService, specializationService);
				break;
			case "2":
				specializationManagementMenu (input, specializationService);
				break;
			case "3":
				StatisticsMenu (input, statisticsService, psychologistService, bookingManagerService, timeSlotService, specializationService);
				break;
			case "4":
				adminMenu = false;
			default:
				System.out.println ("You have to enter one of the listed numbers!");
		}
	}
}

//region AdminPsychologistManagement
private static void psychologistManagementMenu (Scanner input, PsychologistService psychologistService, SpecializationService specializationService) {
	boolean pManMenu = true;
	while (pManMenu) {
		List<Psychologist> psychologists = psychologistService.listAllPsychologist ();
		List<Specialization> specializations = specializationService.getSpecializations ();
		List<Specialization> pSpecs;
		System.out.println ("Would you like to: ");
		System.out.println ("1 - Add a new psychologist");
		System.out.println ("2 - Modify the data of an existing psychologist");
		System.out.println ("3 - Set the specialization of a psychologist");
		System.out.println ("4 - Inactivate a psychologist");
		System.out.println ("5 - Go back");
		
		String adminP = input.nextLine ();
		switch (adminP) {
			case "1":
				psychologistCreationMenu (input, psychologistService, specializationService);
				break;
			case "2":
				psychologistModificationMenu (input, psychologistService, specializationService);
				break;
			case "3":
				pSpecModMenu (input, psychologistService, specializationService);
				break;
			case "4":
				boolean inactivation = true;
				while (inactivation) {
					System.out.println ("Please select which psychologist would you like to inactivate!");
					int i;
					for (i = 0; i < psychologists.size (); i++) {
						System.out.println (i + " " + psychologists.get (i).getPsycholigistName ());
					}
					try {
						int tobeInactivatedPNum = Integer.parseInt (input.nextLine ());
						Psychologist toBeInactivatedP = psychologists.get (tobeInactivatedPNum);
						psychologistService.inactivatePsychologist (toBeInactivatedP);
						System.out.println (toBeInactivatedP.getPsycholigistName () + "was inactivated!");
						inactivation = false;
					} catch (IndexOutOfBoundsException e) {
						System.out.println ("Please enter one of the indexes!");
					}
				}
				break;
			case "5":
				pManMenu = false;
				break;
			default:
				System.out.println ("You have to enter a number listed above");
		}
	}
}

private static void psychologistCreationMenu (Scanner input, PsychologistService psychologistService, SpecializationService specializationService) {
	boolean pCreation = true;
	while (pCreation) {
		List<Specialization> activeSpecializations = specializationService.getActiveSpecializations ();
		
		System.out.println ("Please enter the name!");
		String pName = input.nextLine ();
		System.out.println ("Please enter the Phone number!");
		String pPhone = input.nextLine ();
		System.out.println ("Please enter the Email address!");
		String pEmail = input.nextLine ();
		
		List<Specialization> specsOfNewP = new ArrayList<> ();
		List<Specialization> addableSpecs = new ArrayList<> (activeSpecializations);
		boolean specAdd = true;
		while (specAdd) {
			
			System.out.println ("Please select a specialization!");
			if (addableSpecs.isEmpty ()) {
				System.out.println ("There is no more addable specialization!");
				break;
			}
			int k;
			for (k = 0; k < addableSpecs.size (); k++) {
				System.out.println (k + " " + addableSpecs.get (k).getName ());
			}
			try {
				int toBeAddedSpecNum = Integer.parseInt (input.nextLine ());
				Specialization pSpecToBeAdded = addableSpecs.get (toBeAddedSpecNum);
				
				if (specsOfNewP.contains (pSpecToBeAdded)) {
					throw new IllegalArgumentException ("The selected specialization was already added!");
				}
				specsOfNewP.add (pSpecToBeAdded);
				addableSpecs.remove (pSpecToBeAdded);
				System.out.println (pSpecToBeAdded.getName () + " was added as a specialization!");
			} catch (IndexOutOfBoundsException e) {
				System.out.println ("Please select a number listed above!");
				continue;
			} catch (IllegalArgumentException e) {
				System.out.println (e.getMessage ());
				continue;
			}
			if (addableSpecs.isEmpty ()) {
				System.out.println ("All of the specializations were added");
				break;
			}
			System.out.println ("Would you like to add more specialization?");
			System.out.println ("1 - Yes");
			System.out.println ("2 - No");
			
			String addMoreSpec = input.nextLine ();
			if (!addMoreSpec.equalsIgnoreCase ("1")) {
				specAdd = false;
			}
		}
		Psychologist newPsychologist = psychologistService.createPsychologist (pName, pPhone, pEmail, specsOfNewP);
		System.out.println ("New psychologist was successfully created!");
		pCreation = false;
	}
}

private static void psychologistModificationMenu (Scanner input, PsychologistService psychologistService, SpecializationService specializationService) {
	boolean inPMod = true;
	while (inPMod) {
		List<Psychologist> psychologists = psychologistService.listAllPsychologist ();
		System.out.println ("Please select which Psychologist's data you would like to modify!");
		int i;
		for (i = 0; i < psychologists.size (); i++) {
			System.out.println (i + " " + psychologists.get (i).getPsycholigistName ());
		}
		try {
			int specSetPNum = Integer.parseInt (input.nextLine ());
			Psychologist toBeModifiedPsychologist = psychologists.get (specSetPNum);
			boolean selectedPMod = true;
			while (selectedPMod) {
				System.out.println ("Would you like to modify the psychologist's: ");
				System.out.println ("1 - Name");
				System.out.println ("2 - Phone number");
				System.out.println ("3 - Email");
				System.out.println ("4 - I'm done with the modification of this psychologist");
				
				int modChoice = Integer.parseInt (input.nextLine ());
				switch (modChoice) {
					case 1:
						try {
							System.out.println ("Please enter the new name!");
							String newName = input.nextLine ();
							toBeModifiedPsychologist.setName (newName);
							System.out.println ("The selected psychologist name was successfully modified to: " + newName);
						} catch (Exception e) {
							System.out.println (e.getMessage ());
						}
						break;
					case 2:
						try {
							System.out.println ("Please enter the new Phone number!");
							String newPhone = input.nextLine ();
							toBeModifiedPsychologist.setPhone (newPhone);
							System.out.println ("The selected psychologist name was successfully modified to: " + newPhone);
						} catch (Exception e) {
							System.out.println (e.getMessage ());
						}
						break;
					case 3:
						try {
							System.out.println ("Please enter the new Email address!");
							String newEmail = input.nextLine ();
							toBeModifiedPsychologist.setEmail (newEmail);
							System.out.println ("The selected psychologist name was successfully modified to: " + newEmail);
						} catch (Exception e) {
							System.out.println (e.getMessage ());
						}
						break;
					case 4:
						selectedPMod = false;
						break;
				}
			}
		} catch (IllegalArgumentException | IndexOutOfBoundsException e) {
			System.out.println ("Please enter a number listed above!");
		}
		System.out.println ("Are you done with your modifications?");
		System.out.println ("Press 1 if yes!");
		String valasz = input.nextLine ();
		if (valasz.equalsIgnoreCase ("1")) {
			inPMod = false;
		}
	}
}

private static void pSpecModMenu (Scanner input, PsychologistService psychologistService, SpecializationService specializationService) {
	boolean specSetter = true;
	while (specSetter) {
		List<Psychologist> psychologists = psychologistService.listAllPsychologist ();
		List<Specialization> activeSpecializations = specializationService.getActiveSpecializations ();
		System.out.println ("Would you like to:");
		System.out.println ("1 - Add a specialization");
		System.out.println ("2 - Remove a specialization");
		System.out.println ("3 - Go back");
		
		int specSetChoice = Integer.parseInt (input.nextLine ());
		switch (specSetChoice) {
			case 1:
				try {
					System.out.println ("Please select for which psychologist would you like to set the specialization!");
					int i;
					for (i = 0; i < psychologists.size (); i++) {
						System.out.println (i + " " + psychologists.get (i).getPsycholigistName ());
					}
					int specSetPNum = Integer.parseInt (input.nextLine ());
					Psychologist pszichologusWithSettelendoSpec = psychologists.get (specSetPNum);
					System.out.println ("Please select a specialization!");
					int j;
					for (j = 0; j < activeSpecializations.size (); j++) {
						System.out.println (j + " " + activeSpecializations.get (j).getName ());
					}
					int settelendoSpecNum = Integer.parseInt (input.nextLine ());
					Specialization settelendoSpec = activeSpecializations.get (settelendoSpecNum);
					psychologistService.addPsychologistSpecialization (pszichologusWithSettelendoSpec, settelendoSpec);
					System.out.println (settelendoSpec.getName () + " was successfully added to " + pszichologusWithSettelendoSpec.getPsycholigistName () + "'s specialization list!");
				} catch (IndexOutOfBoundsException e) {
					System.out.println ("Please select a listed number!");
					continue;
				} catch (IllegalArgumentException e) {
					System.out.println ("The selected psychologist already have this specialization set!");
				}
				break;
			case 2:
				try {
					System.out.println ("Please select for which psychologist would you like to set the specialization!");
					int i;
					for (i = 0; i < psychologists.size (); i++) {
						System.out.println (i + " " + psychologists.get (i).getPsycholigistName ());
					}
					int specSetPNum = Integer.parseInt (input.nextLine ());
					Psychologist pszichologusWithSettelendoSpec = psychologists.get (specSetPNum);
					System.out.println ("Please select which of their specialization would you like to remove!");
					List<Specialization> exactPSpecs = pszichologusWithSettelendoSpec.getPsychologistSpecializations ();
					int j;
					for (j = 0; j < exactPSpecs.size (); j++) {
						System.out.println (j + " " + exactPSpecs.get (j).getName ());
					}
					int toBeRemovedSpecNum = Integer.parseInt (input.nextLine ());
					Specialization toBeRemovedSpec = exactPSpecs.get (toBeRemovedSpecNum);
					psychologistService.removePsychologistSpecialization (pszichologusWithSettelendoSpec, toBeRemovedSpec);
					System.out.println (toBeRemovedSpec.getName () + " was successfully removed from " + pszichologusWithSettelendoSpec.getPsycholigistName () + "'s list of specializations!");
				} catch (IndexOutOfBoundsException e) {
					System.out.println ("Please select a listed number!");
					continue;
				} catch (IllegalArgumentException e) {
					System.out.println (e.getMessage ());
				} catch (IllegalStateException e) {
					System.out.println (e.getMessage ());
				}
				break;
			case 3:
				specSetter = false;
				break;
		}
		
	}
}

//enregion
//region AdminSpecManagment
private static void specializationManagementMenu (Scanner input, SpecializationService specializationService) {
	boolean specMenu = true;
	while (specMenu) {
		List<Specialization> activeSpecializations = specializationService.getActiveSpecializations ();
		System.out.println ("What would you like to do?");
		System.out.println ("1 - Add a new Specialization");
		System.out.println ("2 - View active specializations");
		System.out.println ("3 - Modify a specialization");
		System.out.println ("4 - Inactivate specialization");
		System.out.println ("5 - Go back");
		
		int specManchoice = Integer.parseInt (input.nextLine ());
		switch (specManchoice) {
			case 1:
				specAdderSite (input, specializationService);
				break;
			case 2:
				boolean specViewer = true;
				while (specViewer) {
					for (Specialization specialization : activeSpecializations) {
						System.out.println (specialization.getSpecId () + " | " + specialization.getName ());
						System.out.println (specialization.getDescription ());
					}
					System.out.println ("Press 1 to go back");
					String valasz = input.nextLine ();
					if (valasz.equalsIgnoreCase ("1")) {
						specViewer = false;
					}
				}
				break;
			case 3:
				specModSite (input, specializationService);
				break;
			case 4:
				boolean inactivator = true;
				while (inactivator) {
					int j;
					for (j = 0; j < activeSpecializations.size (); j++) {
						System.out.println (j + " " + activeSpecializations.get (j).getName ());
					}
					try {
						int toBeInactivatedSpecNum = Integer.parseInt (input.nextLine ());
						Specialization toBeInactivatedSpec = activeSpecializations.get (toBeInactivatedSpecNum);
						specializationService.inactivateSpec (toBeInactivatedSpec);
						System.out.println (toBeInactivatedSpec.getName () + " was successfully inactivated");
						inactivator = false;
					} catch (IndexOutOfBoundsException e) {
						System.out.println ("Please enter one of the numbers listed");
						continue;
					}
				}
				break;
			case 5:
				specMenu = false;
				break;
			default:
				System.out.println ("Please enter a number listed above!");
			
		}
	}
}

private static void specAdderSite (Scanner input, SpecializationService specializationService) {
	boolean specAdder = true;
	while (specAdder) {
		try {
			System.out.println ("Please enter the name of the new specialization!");
			String sName = input.nextLine ();
			System.out.println ("Please add a description to it!");
			String sDescr = input.nextLine ();
			specializationService.createSpecialization (sName, sDescr);
			System.out.println ("New specialization successfully created");
		} catch (Exception e) {
			System.out.println (e.getMessage ());
		}
		specAdder = false;
	}
}

private static void specModSite (Scanner input, SpecializationService specializationService) {
	boolean specMod = true;
	while (specMod) {
		List<Specialization> specs = specializationService.getSpecializations ();
		System.out.println ("Please select which specialization you would like to modify!");
		int j;
		for (j = 0; j < specs.size (); j++) {
			System.out.println (j + " " + specs.get (j).getName ());
		}
		try {
			int toBeModifiedSpecNum = Integer.parseInt (input.nextLine ());
			Specialization toBeModifiedSpec = specs.get (toBeModifiedSpecNum);
			boolean exactSpecMod = true;
			while (exactSpecMod) {
				
				System.out.println ("Would you like to modify the specilazation's: ");
				System.out.println ("1 - Name");
				System.out.println ("2 - Description");
				System.out.println ("3 - I'm done with the modification of this specialization");
				
				int modChoice = Integer.parseInt (input.nextLine ());
				
				switch (modChoice) {
					case 1:
						try {
							System.out.println ("Please enter the new name!");
							String newName = input.nextLine ();
							toBeModifiedSpec.setName (newName);
							System.out.println ("The selected psychologist name was successfully modified to: " + newName);
						} catch (Exception e) {
							System.out.println (e.getMessage ());
							continue;
						}
						break;
					case 2:
						try {
							System.out.println ("Please enter the new Phone number!");
							String newDescr = input.nextLine ();
							toBeModifiedSpec.setDescription (newDescr);
							System.out.println ("The selected psychologist name was successfully modified to: " + newDescr);
						} catch (Exception e) {
							System.out.println (e.getMessage ());
						}
						break;
					case 3:
						exactSpecMod = false;
				}
			}
		} catch (NumberFormatException | IndexOutOfBoundsException e) {
			System.out.println ("Please select a number listed above");
			continue;
		}
		System.out.println ("Are you done with your modifications?");
		System.out.println ("Press 1 if yes!");
		String valasz = input.nextLine ();
		if (valasz.equalsIgnoreCase ("1")) {
			specMod = false;
		}
		
	}
}

//region AdminStatistics
private static void StatisticsMenu (Scanner input, StatisticsService statisticsService, PsychologistService psychologistService, BookingManagerService bookingManagerService, TimeSlotService timeSlotService, SpecializationService specializationService) {
	boolean inStatisticsView = true;
	while (inStatisticsView) {
		List<Psychologist> psychologists = psychologistService.listAllPsychologist ();
		boolean megvanADate;
		megvanADate = false;
		int startYear = 0;
		while (!megvanADate) {
			System.out.println ("Please select the time period you would like to get statistics in!");
			System.out.println ("Please select the first day of the examined time interval!");
			System.out.println ("Please enter the year of this date (number between 2026 and 2030)!");
			startYear = Integer.parseInt (input.nextLine ());
			if (startYear >= 2026 && startYear <= 2031) {
				megvanADate = true;
			}
			else {
				System.out.println ("Please enter a year between the given period!");
			}
		}
		megvanADate = false;
		int startMonth = 0;
		while (!megvanADate) {
			System.out.println ("Please enter the month of this date (number between 1-12)!");
			startMonth = Integer.parseInt (input.nextLine ());
			if (startMonth >= 1 && startMonth <= 12) {
				megvanADate = true;
			}
			else {
				System.out.println ("Please enter a month between 1-12!");
			}
		}
		megvanADate = false;
		int startDay = 0;
		while (!megvanADate) {
			System.out.println ("Please enter the day of this date (number between 1-31)");
			startDay = Integer.parseInt (input.nextLine ());
			if (startDay >= 1 && startDay <= 31) {
				megvanADate = true;
			}
			else {
				System.out.println ("Please enter a day between 1-28");
			}
		}
		LocalDate startDate;
		try {
			startDate = LocalDate.of (startYear, startMonth, startDay);
		} catch (DateTimeException e) {
			System.out.println ("The entered date doesn't exist (e.g feb 31), please check it and enter the date again!");
			return;
		}
		
		//endregion
		//region endDate selecter
		System.out.println ("Please select the last day of the examined time interval!");
		boolean megvanAzEndDate;
		megvanAzEndDate = false;
		int endYear = 0;
		while (!megvanAzEndDate) {
			System.out.println ("Please enter the year of this date (number between 2026 and 2030)");
			endYear = Integer.parseInt (input.nextLine ());
			if (endYear >= 2026 && endYear <= 2031) {
				megvanAzEndDate = true;
			}
			else {
				System.out.println ("Please enter a year between the given period");
			}
		}
		megvanAzEndDate = false;
		int endMonth = 0;
		while (!megvanAzEndDate) {
			System.out.println ("Please enter the month of this date (number between 1-12)");
			endMonth = Integer.parseInt (input.nextLine ());
			if (endMonth >= 1 && endMonth <= 12) {
				megvanAzEndDate = true;
			}
			else {
				System.out.println ("Please enter a month between 1-12");
			}
		}
		megvanAzEndDate = false;
		int endDay = 0;
		while (!megvanAzEndDate) {
			System.out.println ("Please enter the day of this date (number between 1-31)");
			endDay = Integer.parseInt (input.nextLine ());
			if (endDay >= 1 && endDay <= 31) {
				megvanAzEndDate = true;
			}
			else {
				System.out.println ("Please enter a day between 1-28");
			}
		}
		LocalDate endDate;
		try {
			endDate = LocalDate.of (endYear, endMonth, endDay);
		} catch (DateTimeException e) {
			System.out.println ("The entered date doesn't exist (e.g feb 31), please check it and enter the date again!");
			return;
		}
		
		System.out.println ("What kind of statistics would you like to see?");
		System.out.println ("1 - Kihasznaltsag per a chosen psychologist");
		System.out.println ("2 - Get the most searched specialization");
		System.out.println ("3 - Go back");
		
		String statGet = input.nextLine ();
		switch (statGet) {
			case "1":
				System.out.println ("Please select which Psychologist's data you would like to modify!");
				int i;
				for (i = 0; i < psychologists.size (); i++) {
					System.out.println (i + " " + psychologists.get (i).getPsycholigistName ());
				}
				try {
					int specSetPNum = Integer.parseInt (input.nextLine ());
					Psychologist toBeQueriedP = psychologists.get (specSetPNum);
					double kihasznIndex = statisticsService.getKihasznaltsagPerPsychologist (toBeQueriedP, startDate, endDate);
					System.out.println ("The kihasznaltsagi index for " + toBeQueriedP.getPsycholigistName () + " for the selected period is: " + kihasznIndex + "%.");
				} catch (IndexOutOfBoundsException e) {
					System.out.println ("Please enter a number listed above!");
				} catch (IllegalStateException e) {
					System.out.println (e.getMessage ());
				}
				break;
			case "2":
				try {
					List<Specialization> specializations = statisticsService.getLegkeresettebbSpecialization (startDate, endDate);
					for (Specialization spec : specializations) {
						System.out.println (spec.getName () + " " + statisticsService.getSpecializationCount (spec, startDate, endDate));
					}
				} catch (NullPointerException | NoSuchElementException e) {
					System.out.println ("There is no booking for any specialization in the given time interval!");
				}
				break;
			case "3":
				inStatisticsView = false;
				break;
			default:
				System.out.println ("You have to select a number from 1-3!");
		}
		System.out.println ("Press 0 to go back");
		String backpress = input.nextLine ();
		if (backpress.equalsIgnoreCase ("0")) {
			inStatisticsView = false;
		}
		else {
			System.out.println ("You have to press 0 to go back.");
		}
	}
}

//endregion
//endregion
//region Psychologist
private static void psychologistMenu (Scanner input, PsychologistService psychologistService, TimeSlotService timeSlotService, BookingManagerService bookingManagerService, UserService userService) {
	System.out.println ("Please enter your username!");
	
	List<User> psychologistUsers = userService.getAllPsychologistUser ();
	for (int i = 0; i < psychologistUsers.size (); i++) {
		System.out.println ((i) + " - " + psychologistUsers.get (i).getUsername ());
	}
	int usernameNum;
	
	try {
		usernameNum = Integer.parseInt (input.nextLine ());
	} catch (NumberFormatException e) {
		System.out.println ("Please enter a number listed above");
		return;
	} catch (IndexOutOfBoundsException e) {
		System.out.println ("Please enter a number listed above!");
		return;
	}
	User user = psychologistUsers.get (usernameNum);
	String username = user.getUsername ();
	Psychologist bejelentkezettPsychologist = psychologistService.searchPsychologistByUsername (username);
	
	System.out.println ("Hello, " + bejelentkezettPsychologist.getPsycholigistName () + "!");
	boolean inPsychologistMenu = true;
	while (inPsychologistMenu) {
		System.out.println ("What would you like to do?");
		System.out.println ("1 - Create a new time slot");
		System.out.println ("2 - View my appointments and time slots");
		System.out.println ("3 - Inactivate a time slot");
		System.out.println ("4 - Close appointment");
		System.out.println ("5 - Logout");
		
		String psychologistTevekenyseg = input.nextLine ();
		switch (psychologistTevekenyseg) {
			case "1":
				newTimeSlotCreationSite (input, bejelentkezettPsychologist, timeSlotService);
				break;
			case "2":
				TimeSlotAndAppointmentViewer (input, bookingManagerService, bejelentkezettPsychologist, timeSlotService);
				break;
			case "3":
				TimeSlotInactivatorSite (input, bejelentkezettPsychologist, timeSlotService);
				break;
			case "4":
				try {
					List<Booking> endedBookingsOfAPsychologist = bookingManagerService.getEndedBookings (bejelentkezettPsychologist);
					System.out.println ("Which consultation would you like to close?");
					int i;
					for (i = 0; i < endedBookingsOfAPsychologist.size (); i++) {
						if (!endedBookingsOfAPsychologist.get (i).getStatus ().equals (BookingStatus.completed) && !endedBookingsOfAPsychologist.get (i).getStatus ().equals (BookingStatus.no_show)) {
							System.out.println (i + " " + endedBookingsOfAPsychologist.get (i).getBookingId () + " | " + endedBookingsOfAPsychologist.get (i).getTimeSlot ().getSpecialization ()
									+ " | " + endedBookingsOfAPsychologist.get (i).getTimeSlot ().getStartTime () + " - " + endedBookingsOfAPsychologist.get (i).getTimeSlot ().getSessionEndTime ());
							System.out.println ("Status: " + endedBookingsOfAPsychologist.get (i).getStatus ());
						}
					}
					int toBeClosedBookingNum = Integer.parseInt (input.nextLine ());
					Booking toBeClosedBooking = endedBookingsOfAPsychologist.get (toBeClosedBookingNum);
					System.out.println ("Would you like to set its status to:");
					System.out.println ("1 - Completed");
					System.out.println ("2 - No_Show");
					
					int closedBookingStatus = Integer.parseInt (input.nextLine ());
					if (closedBookingStatus == 1){
						bookingManagerService.completeConsultation (toBeClosedBooking);
						System.out.println ("Booking status is set to completed!");
					}
					else if (closedBookingStatus == 2) {
						bookingManagerService.noShowConsultation (toBeClosedBooking);
						System.out.println ("Booking status is set to no_show!");
					}
					else {
						throw new IllegalArgumentException ("Please select either 1 or 2!");
					}
					
				} catch (IndexOutOfBoundsException e) {
					System.out.println ("Please enter a number listed above");
				}
				catch (IllegalArgumentException e){
					System.out.println (e.getMessage ());
				}
				break;
			case "5":
				inPsychologistMenu = false;
				break;
			default:
				System.out.println ("Please add the number corresponding to the activity you would like to do!");
		}
	}
}

private static void newTimeSlotCreationSite (Scanner input, Psychologist bejelentkezettPsychologist, TimeSlotService timeSlotService) {
	
	System.out.println ("Please select the specialization for the new time slot");
	List<Specialization> psychologistSpecializations = bejelentkezettPsychologist.getPsychologistSpecializations ();
	
	//region specialization selecter
	Specialization chosenSpecialization = null;
	while (chosenSpecialization == null) {
		for (int i = 0; i < psychologistSpecializations.size (); i++) {
			System.out.println ((i) + " - " + psychologistSpecializations.get (i).getName ());
		}
		int chosenSpecNum = Integer.parseInt (input.nextLine ());
		if (chosenSpecNum >= 0 && chosenSpecNum < psychologistSpecializations.size ()) {
			chosenSpecialization = psychologistSpecializations.get (chosenSpecNum);
		}
		else {
			System.out.println ("Please choose from the numbers listed with the specialization.");
		}
	}
	//endregion
	
	//region start time
	System.out.println ("Please add the start time of the new time slot!");
	boolean megvanADate;
	
	megvanADate = false;
	int year = 0;
	while (!megvanADate) {
		System.out.println ("Please enter the year of the new time slot (number between 2026 and 2030)");
		year = Integer.parseInt (input.nextLine ());
		if (year >= 2026 && year <= 2031) {
			megvanADate = true;
		}
		else {
			System.out.println ("Please enter a year between the given period");
		}
	}
	
	megvanADate = false;
	int month = 0;
	while (!megvanADate) {
		System.out.println ("Please enter the month of the new time slot (number between 1-12)");
		month = Integer.parseInt (input.nextLine ());
		if (month >= 1 && month <= 12) {
			megvanADate = true;
		}
		else {
			System.out.println ("Please enter a month between 1-12");
		}
	}
	
	megvanADate = false;
	int day = 0;
	while (!megvanADate) {
		System.out.println ("Please enter the day of the new time slot (number between 1-31)");
		day = Integer.parseInt (input.nextLine ());
		if (day >= 1 && day <= 31) {
			megvanADate = true;
		}
		else {
			System.out.println ("Please enter a day between 1-31");
		}
	}
	
	megvanADate = false;
	int hour = 0;
	while (!megvanADate) {
		System.out.println ("Please enter the hour of start of the time slot (a number between 7-19)");
		hour = Integer.parseInt (input.nextLine ());
		if (hour >= 0 && hour <= 23) {
			megvanADate = true;
		}
		else {
			System.out.println ("Please enter an number between 7 and 19");
		}
	}
	
	megvanADate = false;
	int minute = 0;
	while (!megvanADate) {
		System.out.println ("Please enter the minute: 00, 15, 30 or 45");
		minute = Integer.parseInt (input.nextLine ());
		if (minute == 0 || minute == 15 || minute == 30 || minute == 45) {
			megvanADate = true;
		}
		else {
			System.out.println ("Please enter either 00, 15, 30 or 45)");
		}
	}
	LocalDateTime startTime;
	try {
		startTime = LocalDateTime.of (year, month, day, hour, minute);
	} catch (DateTimeException e) {
		System.out.println ("The entered date doesn't exist (e.g feb 31), please check it and enter the date again!");
		return;
	}
	//endregion
	//region duration
	boolean kiVanValasztvaADuration;
	
	int duration = 0;
	List<Integer> possibleDurations = new ArrayList<Integer> ();
	possibleDurations.add (25);
	possibleDurations.add (50);
	possibleDurations.add (80);
	possibleDurations.add (110);
	kiVanValasztvaADuration = false;
	while (!kiVanValasztvaADuration) {
		System.out.println ("Please select the duration of the time slot:");
		for (int i = 0; i < possibleDurations.size (); i++) {
			System.out.println (i + " - " + possibleDurations.get (i) + " minute");
		}
		int valasztottDuration = Integer.parseInt (input.nextLine ());
		if (valasztottDuration >= 0 && valasztottDuration <= possibleDurations.size ()) {
			duration = possibleDurations.get (valasztottDuration);
			kiVanValasztvaADuration = true;
		}
		else {
			System.out.println ("Please choose from the listed numbers (0-3)");
		}
	}
	//endregion
	//region type
	boolean kiVanValasztvaAType = false;
	List<ConsultationType> possibleTypes = List.of (ConsultationType.values ());
	ConsultationType type = null;
	
	while (!kiVanValasztvaAType) {
		System.out.println ("Please select the type of consultation");
		for (int i = 0; i < possibleTypes.size (); i++) {
			System.out.println (i + " - " + possibleTypes.get (i));
		}
		int valasztottType = Integer.parseInt (input.nextLine ());
		if (valasztottType == 0 || valasztottType == 1) {
			type = possibleTypes.get (valasztottType);
			kiVanValasztvaAType = true;
		}
		else {
			System.out.println ("Please choose from the listed types (0-1)!");
		}
	}
	//endregion
	//region price
	boolean megVanAdvaAPrice;
	
	int price = 0;
	megVanAdvaAPrice = false;
	
	while (!megVanAdvaAPrice) {
		System.out.println ("Please enter the price of the time slot! (between 9000 and 45000");
		int givenPrice = Integer.parseInt (input.nextLine ());
		if (givenPrice >= 9000 && givenPrice <= 45000) {
			price = givenPrice;
			megVanAdvaAPrice = true;
		}
		else {
			System.out.println ("Please enter the price in the declared price range");
		}
		
		
	}
	//endregion
	
	try {
		TimeSlot newTimeSlot = timeSlotService.createTimeSlot (bejelentkezettPsychologist, chosenSpecialization, startTime, duration, type, price);
		System.out.println ("New time slot was created: ");
		System.out.println ("ID: " + newTimeSlot.getSlotId ());
		System.out.println ("Specialization: " + newTimeSlot.getSpecialization ().getName ());
		System.out.println ("Time: " + newTimeSlot.getStartTime () + " - " + newTimeSlot.getSessionEndTime () + " ");
		System.out.println ("Type: " + newTimeSlot.getType ());
	} catch (IllegalStateException e) {
		System.out.println (e.getMessage ());
		return;
	}
}

private static void TimeSlotAndAppointmentViewer (Scanner input, BookingManagerService bookingManagerService, Psychologist bejelentkezettPsychologist, TimeSlotService timeSlotService) {
	boolean viewer = true;
	while (viewer) {
		System.out.println ("What would you like to see?");
		System.out.println ("1 - My active bookings");
		System.out.println ("2 - My time slots");
		System.out.println ("3 - Back");
		
		String viewChoice = input.nextLine ();
		switch (viewChoice) {
			case "1":
				bookingViewer (input, bejelentkezettPsychologist, bookingManagerService);
				break;
			case "2":
				timeSlotViewer (input, timeSlotService, bookingManagerService, bejelentkezettPsychologist);
				break;
			case "3":
				viewer = false;
				break;
			default:
				System.out.println ("Please choose from the numbers listed above");
		}
	}
}

private static void bookingViewer (Scanner input, Psychologist bejelentkezettPsychologist, BookingManagerService bookingManagerService) {
	
	boolean bookingViewerUsed = true;
	
	while (bookingViewerUsed) {
		List<Booking> bookings = bookingManagerService.getAllActiveBookingByPsychologist (bejelentkezettPsychologist);
		if (bookings.isEmpty ()) {
			System.out.println ("Currently you don't have any bookings");
			return;
		}
		for (Booking booking : bookings) {
			System.out.println (booking.getBookingId () + " | " + booking.getTimeSlot ().getSpecialization ().getName ()
					+ " | " + booking.getTimeSlot ().getStartTime () + " - " + booking.getTimeSlot ().getSessionEndTime ()
					+ " | " + booking.getTimeSlot ().getType () + " | " + booking.getStatus ());
			System.out.println ("By: " + booking.getClient ().getName () + " | At: " + booking.getBookedAt ());
		}
		System.out.println ("Press 0 to go back");
		String backpress = input.nextLine ();
		if (backpress.equalsIgnoreCase ("0")) {
			bookingViewerUsed = false;
		}
		else {
			System.out.println ("You have to press 0 to go back.");
		}
	}
	
}

private static void timeSlotViewer (Scanner input, TimeSlotService timeSlotService, BookingManagerService bookingManagerService, Psychologist bejelentkezettPsychologist) {
	
	boolean timeSlotViewerUsed = true;
	
	while (timeSlotViewerUsed) {
		List<Booking> bookings = bookingManagerService.getAllActiveBookingByPsychologist (bejelentkezettPsychologist);
		List<TimeSlot> timeSlots = timeSlotService.getAllTimeSlotByPsychologist (bejelentkezettPsychologist);
		
		
		if (timeSlots.isEmpty ()) {
			System.out.println ("You currently don't have any time slots open.");
			return;
		}
		
		for (TimeSlot timeSlot : timeSlots) {
			System.out.println (timeSlot.getSlotId () + " | " + timeSlot.getSpecialization ().getName ()
					+ " | " + timeSlot.getStartTime () + " - " + timeSlot.getSessionEndTime () + " | " + timeSlot.getType ()
					+ " | " + timeSlot.getPrice ());
			boolean booked = false;
			for (Booking booking : bookings) {
				if (booking.getTimeSlot ().getSlotId ().equalsIgnoreCase (timeSlot.getSlotId ())) {
					System.out.println ("This time slot was booked: " + booking.getBookingId () + " | Is: " + booking.getStatus ()
							+ " | By: " + booking.getClient ().getName () + " | At: " + booking.getBookedAt ());
					booked = true;
					break;
				}
				
			}
			if (!booked) {
				System.out.println ("This time slot is not booked yet");
			}
		}
		System.out.println ("Press 0 to go back");
		String backpress = input.nextLine ();
		if (backpress.equalsIgnoreCase ("0")) {
			timeSlotViewerUsed = false;
		}
		else {
			System.out.println ("You have to press 0 to go back.");
		}
	}
}

private static void TimeSlotInactivatorSite (Scanner input, Psychologist bejelentkezettPsychologist, TimeSlotService timeSlotService) {
	boolean timeSlotInactivatorRuns = true;
	
	while (timeSlotInactivatorRuns) {
		List<TimeSlot> timeSlots = timeSlotService.getAllTimeSlotByPsychologist (bejelentkezettPsychologist);
		
		
		if (timeSlots.isEmpty ()) {
			System.out.println ("You currently don't have any time slots open.");
			return;
		}
		int i;
		for (i = 0; i < timeSlots.size (); i++) {
			System.out.println (i + " - " + timeSlots.get (i).getSlotId () + " | " + timeSlots.get (i).getSpecialization ().getName ()
					+ " | " + timeSlots.get (i).getStartTime () + " - " + timeSlots.get (i).getSessionEndTime ());
		}
		System.out.println ("Which one would you like to inactivate?");
		
		int toBeInactivated = Integer.parseInt (input.nextLine ());
		
		timeSlots.get (toBeInactivated).setActive (false);
		
		if (!timeSlots.get (toBeInactivated).isActive ()) {
			System.out.println ("The selected time slot was successfully inactivated!");
		}
		else {
			throw new IllegalStateException ("The selected time slot couldn't be inactivated");
		}
		
		System.out.println ("Press 0 to go back");
		String backpress = input.nextLine ();
		if (backpress.equalsIgnoreCase ("0")) {
			timeSlotInactivatorRuns = false;
		}
		else {
			System.out.println ("You have to press 0 to go back.");
		}
	}
}

//endregion
//region Client
private static void clientMenu (Scanner input, BookingManagerService bookingManagerService, TimeSlotService timeSlotService, WaitingListService waitingListService, PsychologistService psychologistService, SpecializationService specializationService) {
	//region login
	UserService us = new UserService ();
	List<User> clientUsers = us.userRepository.getClientUserList ();
	System.out.println ("Please select your username!");
	for (int i = 0; i < clientUsers.size (); i++) {
		System.out.println ((i) + " - " + clientUsers.get (i).getUsername ());
	}
	
	int usernameNum;
	
	try {
		usernameNum = Integer.parseInt (input.nextLine ());
	} catch (NumberFormatException e) {
		System.out.println ("Please enter a number listed above");
		return;
	} catch (IndexOutOfBoundsException e) {
		System.out.println ("Please enter a number listed above!");
		return;
	}
	User user = psychologistUsers.get (usernameNum);
	String username = user.getUsername ();
	Psychologist bejelentkezettPsychologist = psychologistService.searchPsychologistByUsername (username);
	
	int usernameNum;
	try {
		username = Integer.parseInt (input.nextLine ());
		
	} catch (NumberFormatException e) {
		System.out.println ("Please enter a number listed above");
		return;
	} catch (IndexOutOfBoundsException e) {
		System.out.println ("Please enter a number listed above!");
		return;
	}
	User clientUser = clientUsers.get (usernameNum);
	String username = clientUser.getUsername ();
	Client bejelentkezettClient = cl
	System.out.println ("Hello, " + bejelentkezettClient.getName () + "!");
	//endregion
	boolean inClientMenu = true;
	while (inClientMenu) {
		System.out.println ("What would you like to do?");
		System.out.println ("1 - Book an appointment");
		System.out.println ("2 - Stand in a waiting list queue");
		System.out.println ("3 - View my bookings and waiting list entries");
		System.out.println ("4 - Cancel my appointment");
		System.out.println ("5 - Logout");
		
		String clientTevekenyseg = input.nextLine ();
		switch (clientTevekenyseg) {
			case "1":
				BookingSite (input, bejelentkezettClient, timeSlotService, psychologistService, specializationService, bookingManagerService, waitingListService);
				break;
			case "2":
				WaitingListSite (input, bejelentkezettClient, bookingManagerService, waitingListService, specializationService, psychologistService);
				break;
			case "3":
				BookingAndWaitingListViewer (input, bookingManagerService, bejelentkezettClient, timeSlotService, waitingListService);
				break;
			case "4":
				BookingCancellationSite (input, bejelentkezettClient, bookingManagerService);
				break;
			case "5":
				inClientMenu = false;
				break;
			default:
				System.out.println ("Please enter the number corresponding to the activity you would like to do!");
		}
	}
}

private static void BookingSite (Scanner input, Client bejelentkezettClient, TimeSlotService timeSlotService, PsychologistService psychologistService, SpecializationService specializationService, BookingManagerService bookingManagerService, WaitingListService waitingListService) {
	
	List<Psychologist> psychologists = psychologistService.listAllPsychologist ();
	List<Specialization> specializations = specializationService.getSpecializations ();
	
	boolean bookingSiteMenu = true;
	while (bookingSiteMenu) {
		List<TimeSlot> timeSlots = timeSlotService.getAllBookableTimeSlot ();
		System.out.println ("Would you like to search the possible appointments by:");
		System.out.println ("1 - Psychologist");
		System.out.println ("2 - Specializations");
		System.out.println ("3 - Date");
		System.out.println ("4 - Go back");
		
		String searchParameter = input.nextLine ();
		switch (searchParameter) {
			//region case 1
			case "1":
				System.out.println ("Which psychologist would you like to select?");
				int i;
				for (i = 0; i < psychologists.size (); i++) {
					System.out.println (i + " - " + psychologists.get (i).getPsycholigistName ());
				}
				int selectedPsychologist = Integer.parseInt (input.nextLine ());
				Psychologist keresendoPsychologist = psychologists.get (selectedPsychologist);
				timeSlots = timeSlotService.getAllBookableTimeSlotByPsychologist (keresendoPsychologist);
				break;
			//endregion
			//region case 2
			case "2":
				System.out.println ("Which specialization would you like to select?");
				int y;
				for (y = 0; y < specializations.size (); y++) {
					System.out.println (y + " - " + specializations.get (y).getName ());
				}
				int selectedSpec = Integer.parseInt (input.nextLine ());
				Specialization keresendoSpec = specializations.get (selectedSpec);
				timeSlots = timeSlotService.getBookableTimeSlotBySpecialization (keresendoSpec);
				break;
			//endregion
			//region case 3
			case "3":
				System.out.println ("Please enter the date you're searching for!");
				boolean megvanADate;
				megvanADate = false;
				int year = 0;
				while (!megvanADate) {
					System.out.println ("Please enter the year of this date (number between 2026 and 2030)");
					year = Integer.parseInt (input.nextLine ());
					if (year >= 2026 && year <= 2031) {
						megvanADate = true;
					}
					else {
						System.out.println ("Please enter a year between the given period");
					}
				}
				megvanADate = false;
				int month = 0;
				while (!megvanADate) {
					System.out.println ("Please enter the month of this date (number between 1-12)");
					month = Integer.parseInt (input.nextLine ());
					if (month >= 1 && month <= 12) {
						megvanADate = true;
					}
					else {
						System.out.println ("Please enter a month between 1-12");
					}
				}
				megvanADate = false;
				int day = 0;
				while (!megvanADate) {
					System.out.println ("Please enter the day of this date (number between 1-31)");
					day = Integer.parseInt (input.nextLine ());
					if (day >= 1 && day <= 31) {
						megvanADate = true;
					}
					else {
						System.out.println ("Please enter a day between 1-28");
					}
				}
				LocalDate givenDate;
				try {
					givenDate = LocalDate.of (year, month, day);
				} catch (DateTimeException e) {
					System.out.println ("The entered date doesn't exist (e.g feb 31), please check it and enter the date again!");
					return;
				}
				timeSlots = timeSlotService.getAllTimeSlotByDate (givenDate);
				break;
			//endregion
			case "4":
				bookingSiteMenu = false;
				break;
		}
		if (timeSlots.isEmpty ()) {
			boolean waitingListJoinQ = true;
			while (waitingListJoinQ) {
				System.out.println ("There's no available time slot based on the entered search parameter.");
				System.out.println ("Would you like to join a waiting list queue?");
				System.out.println ("1 - Yes");
				System.out.println ("2 - No");
				int answer = Integer.parseInt (input.nextLine ());
				switch (answer) {
					case 1:
						WaitingListSite (input, bejelentkezettClient, bookingManagerService, waitingListService, specializationService, psychologistService);
						waitingListJoinQ = false;
						break;
					case 2:
						waitingListJoinQ = false;
						break;
					default:
						System.out.println ("Please select either 1 or 2.");
				}
			}
			continue;
		}
		for (int z = 0; z < timeSlots.size (); z++) {
			System.out.println (z + " - " + timeSlots.get (z).getPsychologist ().getPsycholigistName () + " | "
					+ timeSlots.get (z).getSpecialization ().getName () + " | "
					+ timeSlots.get (z).getStartTime () + "-" + timeSlots.get (z).getSessionEndTime () + " | "
					+ timeSlots.get (z).getType ());
			System.out.println ("Price: " + timeSlots.get (z).getPrice () + " Ft");
		}
		System.out.println ("Which time slot would you like to book?");
		try {
			int toBeBookedTimeSlotNum = Integer.parseInt (input.nextLine ());
			TimeSlot toBeBookedTimeSlot = timeSlots.get (toBeBookedTimeSlotNum);
			Booking newBooking = bookingManagerService.foglal (bejelentkezettClient, toBeBookedTimeSlot);
			System.out.println (newBooking.getBookingId () + "booking was successful!");
		} catch (IndexOutOfBoundsException | IllegalArgumentException e) {
			System.out.println ("Please enter a listed number from above");
		}
		System.out.println ("Press 0 to go back");
		String backpress = input.nextLine ();
		if (backpress.equalsIgnoreCase ("0")) {
			bookingSiteMenu = false;
		}
		else {
			System.out.println ("You have to press 0 to go back.");
		}
	}
}

private static void WaitingListSite (Scanner input, Client bejelentkezettClient, BookingManagerService bookingManagerService, WaitingListService waitingListService, SpecializationService specializationService, PsychologistService psychologistService) {
	boolean inWaitingListSite = true;
	while (inWaitingListSite) {
		//region creatingWaitingList
		List<Psychologist> psychologists = psychologistService.listAllPsychologist ();
		List<Specialization> specializations = specializationService.getSpecializations ();
		
		//region startDate selecter
		System.out.println ("Please enter the date of your first availability");
		boolean megvanADate;
		megvanADate = false;
		int startYear = 0;
		while (!megvanADate) {
			System.out.println ("Please enter the year of this date (number between 2026 and 2030)!");
			startYear = Integer.parseInt (input.nextLine ());
			if (startYear >= 2026 && startYear <= 2031) {
				megvanADate = true;
			}
			else {
				System.out.println ("Please enter a year between the given period!");
			}
		}
		megvanADate = false;
		int startMonth = 0;
		while (!megvanADate) {
			System.out.println ("Please enter the month of this date (number between 1-12)!");
			startMonth = Integer.parseInt (input.nextLine ());
			if (startMonth >= 1 && startMonth <= 12) {
				megvanADate = true;
			}
			else {
				System.out.println ("Please enter a month between 1-12!");
			}
		}
		megvanADate = false;
		int startDay = 0;
		while (!megvanADate) {
			System.out.println ("Please enter the day of this date (number between 1-31)");
			startDay = Integer.parseInt (input.nextLine ());
			if (startDay >= 1 && startDay <= 31) {
				megvanADate = true;
			}
			else {
				System.out.println ("Please enter a day between 1-28");
			}
		}
		LocalDate startDate;
		try {
			startDate = LocalDate.of (startYear, startMonth, startDay);
		} catch (DateTimeException e) {
			System.out.println ("The entered date doesn't exist (e.g feb 31), please check it and enter the date again!");
			return;
		}
		
		//endregion
		//region endDate selecter
		System.out.println ("Please select the date of your last availability");
		boolean megvanAzEndDate;
		megvanAzEndDate = false;
		int endYear = 0;
		while (!megvanAzEndDate) {
			System.out.println ("Please enter the year of this date (number between 2026 and 2030)");
			endYear = Integer.parseInt (input.nextLine ());
			if (endYear >= 2026 && endYear <= 2031) {
				megvanAzEndDate = true;
			}
			else {
				System.out.println ("Please enter a year between the given period");
			}
		}
		megvanAzEndDate = false;
		int endMonth = 0;
		while (!megvanAzEndDate) {
			System.out.println ("Please enter the month of this date (number between 1-12)");
			endMonth = Integer.parseInt (input.nextLine ());
			if (endMonth >= 1 && endMonth <= 12) {
				megvanAzEndDate = true;
			}
			else {
				System.out.println ("Please enter a month between 1-12");
			}
		}
		megvanAzEndDate = false;
		int endDay = 0;
		while (!megvanAzEndDate) {
			System.out.println ("Please enter the day of this date (number between 1-31)");
			endDay = Integer.parseInt (input.nextLine ());
			if (endDay >= 1 && endDay <= 31) {
				megvanAzEndDate = true;
			}
			else {
				System.out.println ("Please enter a day between 1-28");
			}
		}
		LocalDate endDate;
		try {
			endDate = LocalDate.of (endYear, endMonth, endDay);
		} catch (DateTimeException e) {
			System.out.println ("The entered date doesn't exist (e.g feb 31), please check it and enter the date again!");
			return;
		}
		
		//endregion
		
		System.out.println ("Would you like to join the Waiting List by:");
		System.out.println ("1 - Psychologist");
		System.out.println ("2 - Specialization");
		System.out.println ("3 - Both Psychologist and Specialization");
		
		int waitingListQueueEntry = Integer.parseInt (input.nextLine ());
		switch (waitingListQueueEntry) {
			case 1:
				System.out.println ("Which psychologist would you like to select?");
				int i;
				for (i = 0; i < psychologists.size (); i++) {
					System.out.println (i + " - " + psychologists.get (i).getPsycholigistName ());
				}
				int selectedPsychologist = Integer.parseInt (input.nextLine ());
				Psychologist waitingListEntryPsychologist = psychologists.get (selectedPsychologist);
				try {
					WaitingListItem newWaitingListEntryP = waitingListService.jelentkezik (bejelentkezettClient, startDate, endDate, waitingListEntryPsychologist, null);
					System.out.println ("You've joined the waiting list of " + waitingListEntryPsychologist.getPsycholigistName ());
				} catch (IllegalStateException e) {
					System.out.println (e.getMessage ());
					return;
				}
				break;
			case 2:
				System.out.println ("Which specialization would you like to select?");
				int x;
				for (x = 0; x < specializations.size (); x++) {
					System.out.println (x + " - " + specializations.get (x).getName ());
				}
				int selectedSpec = Integer.parseInt (input.nextLine ());
				Specialization waitingListEntrySpec = specializations.get (selectedSpec);
				WaitingListItem newWaitingListEntryS = waitingListService.jelentkezik (bejelentkezettClient, startDate, endDate, null, waitingListEntrySpec);
				System.out.println ("You've joined the waiting list for " + waitingListEntrySpec.getName () + "session");
				break;
			case 3:
				System.out.println ("Which psychologist would you like to select?");
				int j;
				for (j = 0; j < psychologists.size (); j++) {
					System.out.println (j + " - " + psychologists.get (j).getPsycholigistName ());
				}
				int selectedPsychologistB = Integer.parseInt (input.nextLine ());
				Psychologist waitingListEntryPsychologistB = psychologists.get (selectedPsychologistB);
				System.out.println ("Which specialization would you like to select?");
				int y;
				for (y = 0; y < specializations.size (); y++) {
					System.out.println (y + " - " + specializations.get (y).getName ());
				}
				int selectedSpecB = Integer.parseInt (input.nextLine ());
				Specialization waitingListEntrySpecB = specializations.get (selectedSpecB);
				try {
					WaitingListItem waitingListItem = waitingListService.jelentkezik (bejelentkezettClient, startDate, endDate, waitingListEntryPsychologistB, waitingListEntrySpecB);
					System.out.println ("You've joined the waiting list of " + waitingListEntryPsychologistB.getPsycholigistName () + "for their" + waitingListEntrySpecB.getName () + "session!");
				} catch (IllegalStateException e) {
					System.out.println (e.getMessage ());
					return;
				}
				break;
			
		}
		//endregion
		System.out.println ("Press 0 to go back");
		String backpress = input.nextLine ();
		if (backpress.equalsIgnoreCase ("0")) {
			inWaitingListSite = false;
		}
		else {
			System.out.println ("You have to press 0 to go back.");
		}
	}
}

private static void BookingAndWaitingListViewer (Scanner input, BookingManagerService bookingManagerService, Client bejelentkezettClient, TimeSlotService timeSlotService, WaitingListService waitingListService) {
	boolean bwlViewerActive = true;
	while (bwlViewerActive) {
		List<WaitingListItem> waitingListItems = waitingListService.getWaitingListJelentkezesByClient (bejelentkezettClient);
		List<Booking> bookings = bookingManagerService.getAllBookingByClient (bejelentkezettClient);
		
		System.out.println ("Would you like to:");
		System.out.println ("1 - View my bookings");
		System.out.println ("2 - View my waiting list entries");
		
		String viewChoice = input.nextLine ();
		switch (viewChoice) {
			case "1":
				for (Booking booking : bookings) {
					System.out.println (booking.getTimeSlot ().getPsychologist ().getPsycholigistName () + " | " + booking.getTimeSlot ().getSpecialization ().getName () + " | "
							+ " | " + booking.getTimeSlot ().getStartTime () + " - " + booking.getTimeSlot ().getSessionEndTime () + " | " + booking.getTimeSlot ().getType ());
					System.out.println ("The booking status is:" + booking.getStatus ());
				}
				break;
			case "2":
				String psychologistName;
				String specializationName;
				for (WaitingListItem waitingListItem : waitingListItems) {
					if (waitingListItem.getPsychologist () == null) {
						psychologistName = "No psychologist were selected";
					}
					else {
						psychologistName = waitingListItem.getPsychologist ().getPsycholigistName ();
					}
					if (waitingListItem.getSpecialization () == null) {
						specializationName = "No specialization were selected";
					}
					else {
						specializationName = waitingListItem.getSpecialization ().getName ();
					}
					System.out.println ("Selected Psychologist: " + psychologistName + " | Selected Specialization: " + specializationName
							+ " | Preferred date interval: " + waitingListItem.getPreferredStartDate () + " - " + waitingListItem.getPreferredEndDate ());
					System.out.println ("The status of this waiting list entry: " + waitingListItem.getStatus ());
				}
				break;
			default:
				System.out.println ("You have to select either 1 or 2");
				return;
		}
		System.out.println ("Press 0 to go back");
		String backpress = input.nextLine ();
		if (backpress.equalsIgnoreCase ("0")) {
			bwlViewerActive = false;
		}
		else {
			System.out.println ("You have to press 0 to go back.");
		}
	}
	
}

private static void BookingCancellationSite (Scanner input, Client bejelentkezettClient, BookingManagerService bookingManagerService) {
	boolean inBCancellation = true;
	while (inBCancellation) {
		System.out.println ("Please select the booking you would like to cancel!");
		List<Booking> clientBookings = bookingManagerService.getAllBookingByClient (bejelentkezettClient);
		int i;
		for (i = 0; i < clientBookings.size (); i++) {
			System.out.println (i + " - " + clientBookings.get (i).getTimeSlot ().getPsychologist ().getPsycholigistName () + " | "
					+ clientBookings.get (i).getTimeSlot ().getSpecialization ().getName () + " | "
					+ clientBookings.get (i).getTimeSlot ().getStartTime () + " - " + clientBookings.get (i).getTimeSlot ().getSessionEndTime ());
		}
		int cancellableIndex = Integer.parseInt (input.nextLine ());
		Booking toBeCancelledBooking = clientBookings.get (cancellableIndex);
		try {
			bookingManagerService.lemond (toBeCancelledBooking);
			System.out.println ();
		} catch (IllegalStateException e) {
			System.out.println (e.getMessage ());
		}
		
		System.out.println ("Press 0 to go back");
		String backpress = input.nextLine ();
		if (backpress.equalsIgnoreCase ("0")) {
			inBCancellation = false;
		}
		else {
			System.out.println ("You have to press 0 to go back.");
		}
	}
}
//endregion