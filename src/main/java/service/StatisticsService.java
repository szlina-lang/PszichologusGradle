package service;

import models.*;
import repository.BookingRepository;
import repository.SpecializationRepository;
import repository.TimeSlotRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;


public class StatisticsService {
	private final BookingRepository bookingRepository = BookingRepository.getInstance ();
	private final TimeSlotRepository timeSlotRepository = TimeSlotRepository.getInstance ();
	private final SpecializationRepository specializationRepository = SpecializationRepository.getInstance ();
	

	public int sumBookingOfAPsychologist (Psychologist p, LocalDate start, LocalDate end){
		List<Booking> bookingsByPeriod = bookingRepository.searchBookingsByPeriod (start, end);
		return bookingsByPeriod.stream ().filter (booking ->booking.getTimeSlot ().getPsychologist ().equals (p))
				.filter (booking -> booking.getStatus () != BookingStatus.cancelled)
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
		return (double) sumBookingOfAPsychologist(p,start,end) / sumTimeSlot * 100;
	}
	
	public long getSpecializationCount(Specialization spec, LocalDate start, LocalDate end){
		List<Booking> bookingsByPeriod = bookingRepository.searchBookingsByPeriod (start, end);
		return bookingsByPeriod.stream ().filter (booking -> booking.getTimeSlot ().getSpecialization ().equals (spec)).count ();
	}
	
	public List<Specialization> getLegkeresettebbSpecialization (LocalDate start, LocalDate end){
		List<Specialization> specializations = specializationRepository.list ();
		return specializations.stream ().sorted (Comparator.comparingLong ( (Specialization specialization) -> getSpecializationCount (specialization, start, end))).toList ();
	}
	
	
	
	
	
}
