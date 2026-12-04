import com.google.gson.Gson;
import models.*;

import java.util.Scanner;

import repository.*;
import service.*;

import java.time.LocalDateTime;

/*static void serialize(){
	Gson gson = new Gson ();
	String content = "{}";
	gson.fromJson (content);
}*/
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
	userService.createPsychologistUser (PsychologistRepository.getInstance ().getPsychologistById ("PSY01"), "Ili1234");
	userService.createClientUser (ClientRepository.getInstance ().getClientById ("CLI01"), "hTomi5678");
	//endregion
	//region time slot creation
	TimeSlotService timeSlotService = new TimeSlotService ();
	timeSlotService.createTimeSlot (PsychologistRepository.getInstance ().getPsychologistById ("PSY01"), SpecializationRepository.getInstance ().getSpecializationById ("SPEC01"),LocalDateTime.of (2027,4,12,14,0),50,ConsultationType.personal,18900);
	timeSlotService.createTimeSlot (PsychologistRepository.getInstance ().getPsychologistById ("PSY01"), SpecializationRepository.getInstance ().getSpecializationById ("SPEC01"),LocalDateTime.of (2027,5,13,15,0),50,ConsultationType.personal,18900);
	//endregion
	//region service init
	Scanner input = new Scanner (System.in);
	PsychologistService psychologistService = new PsychologistService ();
	
	BookingManagerService bookingManagerService = new BookingManagerService ();
	WaitingListService waitingListService = new WaitingListService ();
	SpecializationService specializationService = new SpecializationService ();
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
				adminMenu (input);
				break;
			case "2":
				psychologistMenu (input, psychologistService, timeSlotService, bookingManagerService);
				break;
			case "3":
				ClientMenu (input, bookingManagerService, timeSlotService, waitingListService, psychologistService, specializationService);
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


private static void adminMenu (Scanner input) {

}

private static void psychologistMenu (Scanner input, PsychologistService psychologistService, TimeSlotService timeSlotService, BookingManagerService bookingManagerService) {
	System.out.println ("Please enter your username!");
	UserService us = new UserService ();
	List<User> psychologistUsers = us.userRepository.getPsychologistUserList ();
	for (int i = 0; i < psychologistUsers.size (); i++) {
		System.out.println ((i) + " - " + psychologistUsers.get (i).getUsername ());
	}
	int username;
	User user;
	try {
		username = Integer.parseInt (input.nextLine ());
		user = psychologistUsers.get (username);
	} catch (NumberFormatException e) {
		System.out.println ("Please enter a number listed above");
		return;
	} catch (IndexOutOfBoundsException e) {
		System.out.println ("Please enter a number listed above!");
		return;
	}
	
	String id = user.getUserId ();
	Psychologist bejelentkezettPsychologist = us.psychologistRepository.getPsychologistById (id);
	
	System.out.println ("Hello, " + bejelentkezettPsychologist.getPsycholigistName () + "!");
	boolean inPsychologistMenu = true;
	while (inPsychologistMenu) {
		System.out.println ("What would you like to do?");
		System.out.println ("1 - Create a new time slot");
		System.out.println ("2 - View my appointments and time slots");
		System.out.println ("3 - Inactivate a time slot");
		System.out.println ("4 - Logout");
		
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
			System.out.println ("Please enter a day between 1-28");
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
				}
			}
			if (!booked) {
				System.out.println ("This time slot is not booked yet");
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
		
		if (timeSlots.get (toBeInactivated).isActive () == false) {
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

private static void ClientMenu (Scanner input, BookingManagerService bookingManagerService, TimeSlotService timeSlotService, WaitingListService waitingListService, PsychologistService psychologistService, SpecializationService specializationService) {
	//region login
	UserService us = new UserService ();
	List<User> clientUsers = us.userRepository.getClientUserList ();
	System.out.println ("Please select your username!");
	for (int i = 0; i < clientUsers.size (); i++) {
		System.out.println ((i) + " - " + clientUsers.get (i).getUsername ());
	}
	int username;
	User user;
	try {
		username = Integer.parseInt (input.nextLine ());
		user = clientUsers.get (username);
	} catch (NumberFormatException e) {
		System.out.println ("Please enter a number listed above");
		return;
	} catch (IndexOutOfBoundsException e) {
		System.out.println ("Please enter a number listed above!");
		return;
	}
	
	String id = user.getUserId ();
	Client bejelentkezettClient = us.clientRepository.getClientById (id);
	System.out.println ("Hello, " + bejelentkezettClient.getName () + "!");
	//endregion
	boolean inClientMenu = true;
	while (inClientMenu) {
		System.out.println ("What would you like to do?");
		System.out.println ("1 - Book an appointment");
		System.out.println ("2 - Stand in a waiting list queue");
		System.out.println ("3 - View my bookings and waiting list entries");
		System.out.println ("4 - Logout");
		
		String clientTevekenyseg = input.nextLine ();
		switch (clientTevekenyseg) {
			case "1":
				BookingSite (input, bejelentkezettClient, timeSlotService, psychologistService, specializationService);
				break;
			case "2":
				WaitingListSite (input, bookingManagerService, waitingListService);
				break;
			case "3":
				BookingaAndWaitingListViewer (input, bookingManagerService, bejelentkezettClient, timeSlotService);
				break;
			case "4":
				inClientMenu = false;
				break;
			default:
				System.out.println ("Please enter the number corresponding to the activity you would like to do!");
		}
	}
}

private static void BookingSite (Scanner input, Client bejelentkezettClient, TimeSlotService timeSlotService, PsychologistService psychologistService, SpecializationService specializationService) {
	
	
	List<Psychologist> psychologists = psychologistService.listAllPsychologist ();
	List<Specialization> specializations = specializationService.getSpecializations ();
	boolean bookingSiteMenu = true;
	while (bookingSiteMenu) {
		List<TimeSlot> timeSlots = timeSlotService.getAllBookableTimeSlot ();
		System.out.println ("Would you like to search by:");
		System.out.println ("1 - Psychologist");
		System.out.println ("2 - Specializations");
		System.out.println ("3 - Date");
		
		String searchParameter = input.nextLine ();
		switch (searchParameter) {
			case "1":
				System.out.println ("Which psychologist would you like to select?");
				int i;
				for (i = 0; i < psychologists.size (); i++) {
					System.out.println (i + " - " + psychologists.get (i).getPsycholigistName ());
				}
				int selectedPsychologist = Integer.parseInt (input.nextLine ());
				Psychologist keresendoPsychologist = psychologists.get (selectedPsychologist);
				List<TimeSlot> timeSlotsofAPsychologist = timeSlotService.getAllBookableTimeSlotByPsychologist (keresendoPsychologist);
				for (int x = 0; x < timeSlotsofAPsychologist.size (); x++) {
					System.out.println (x + " " + timeSlotsofAPsychologist.get (x).getPsychologist ().getPsycholigistName () + " | "
							+ timeSlotsofAPsychologist.get (x).getSpecialization ().getName () + " | "
							+ timeSlotsofAPsychologist.get (x).getStartTime () + "-" + timeSlotsofAPsychologist.get (x).getSessionEndTime () + " | "
							+ timeSlotsofAPsychologist.get (x).getType ());
					System.out.println ("Price: " + timeSlotsofAPsychologist.get (x).getPrice () + " Ft");
				}
				
				break;
			case "2":
				break;
			case "3":
				break;
		}
	}
}


private static void WaitingListSite (Scanner input, BookingManagerService bookingManagerService, WaitingListService waitingListService) {

}

private static void BookingaAndWaitingListViewer (Scanner input, BookingManagerService bookingManagerService, Client bejelentkezettClient, TimeSlotService timeSlotService) {

}
