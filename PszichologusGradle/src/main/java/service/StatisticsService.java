package service;

import models.Booking;
import models.Psychologist;
import models.Specialization;
import models.TimeSlot;
import repository.BookingRepository;
import repository.SpecializationRepository;
import repository.TimeSlotRepository;

import java.time.LocalDate;
import java.util.List;


public class StatisticsService {
	private final BookingRepository bookingRepository = BookingRepository.getInstance ();
	private final TimeSlotRepository timeSlotRepository = TimeSlotRepository.getInstance ();
	private final SpecializationRepository specializationRepository = SpecializationRepository.getInstance ();
	/*
	jelenlegi működés: létrehozza a pszichológus szerinti szűrést és a intervallum szerinti szűrést
	ezeknek veszi a metszetét
	 */
	public int sumBookingTimeOfAPsychologist (Psychologist psychologist, LocalDate start, LocalDate end) {
		List<Booking> bookingsByPeriod = bookingRepository.searchBookingsByPeriod (start, end);
		List <Booking> bookingsByPsychologist = bookingRepository.searchBookingByPsychologist (psychologist);
		return bookingsByPeriod.stream ().filter (bookingsByPsychologist::contains)
				.mapToInt (booking -> booking.getTimeSlot ().getDurationMinutes ()).sum ();
	}
	
	/*
	amit el tudok még képzelni az az, hogy a repo-ban meghagyjuk az intervallumkeresést
	(a pszichológus szerinti szűrés nem is fog kelleni) és utána
	itt leszűrjük a pszichológusra és azokat a időtartamokat összeadjuk
	 */
	public int sumBookingOfAPsychologistV2 (Psychologist p, LocalDate start, LocalDate end){
		List<Booking> bookingsByPeriod = bookingRepository.searchBookingsByPeriod (start, end);
		return bookingsByPeriod.stream ().filter (booking ->booking.getTimeSlot ().getPsychologist ().equals (p))
				.mapToInt (booking -> booking.getTimeSlot ().getDurationMinutes ()).sum ();
	}
	public int sumTimeSlotDurationInPeriodOfAPsychologist (Psychologist p, LocalDate start, LocalDate end) {
		List <TimeSlot> timeSlotsByPeriod = timeSlotRepository.searchTimeSlotByPeriod (start, end);
		return timeSlotsByPeriod.stream ().filter (timeSlot -> timeSlot.getPsychologist ().equals (p))
				.mapToInt (TimeSlot::getDurationMinutes).sum ();
	}
	
	public double getKihasznaltsagPerPsychologist (Psychologist p, LocalDate start, LocalDate end){
		int sumTimeSlot = sumTimeSlotDurationInPeriodOfAPsychologist (p, start, end);
		if (sumTimeSlot == 0){
			throw new IllegalStateException ("There are no recorded time slots in the selected period");
		}
		return (double) sumBookingTimeOfAPsychologist(p,start,end) / sumTimeSlot * 100;
	}
	
	public long getLegkeresettebbSpecialization(LocalDate start, LocalDate end){
		List<Booking> bookingsByPeriod = bookingRepository.searchBookingsByPeriod (start, end);
		List<Specialization> specializations = specializationRepository.list ();
		return bookingsByPeriod.size ();

		
	}
	
	
	
	
}
