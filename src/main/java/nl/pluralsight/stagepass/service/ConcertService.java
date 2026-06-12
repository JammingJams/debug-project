package nl.pluralsight.stagepass.service;

import nl.pluralsight.stagepass.dto.ConcertDTO;
import nl.pluralsight.stagepass.model.Booking;
import nl.pluralsight.stagepass.model.Concert;
import nl.pluralsight.stagepass.repository.BookingRepository;
import nl.pluralsight.stagepass.repository.ConcertRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ConcertService {

    private final ConcertRepository concertRepository;
    private final BookingRepository bookingRepository;

    public ConcertService(ConcertRepository concertRepository, BookingRepository bookingRepository) {
        this.concertRepository = concertRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<Concert> getAllConcerts() {
        return concertRepository.findAll();
    }

    public Optional<Concert> getConcertById(Long id) {
        return concertRepository.findById(id);
    }

    public List<Concert> getConcertByArtists(Long artistId) {
        return concertRepository.findByArtistId(artistId);
    }

    public List<Concert> getUpcomingConcerts() {
        return concertRepository.findByDateAfterOrderByDateAsc(LocalDate.now());
    }

    public Optional<ConcertDTO> getSummaryOfConcertById(Long id) {
        //What this does is it sorts through all the bookings seeing if the concert ID matches
        List<Booking> booking = bookingRepository.findByConcertId(id);
        Optional<Concert> concert = concertRepository.findById(id);
        if (booking.isEmpty() || concert.isEmpty()) {
            return Optional.empty();
        }

        //Initialize the data so we can create a new instance
        Long concertId = id;
        String concertTitle = concert.get().getTitle();
        int totalSeats = concert.get().getTotalSeats();
        int availableSeats = concert.get().getAvailableSeats();

        //We loop through values to retrieve their sum
        int seatsBooked = booking.stream().mapToInt(b -> b.getNumberOfTickets()).sum();
        BigDecimal totalRevenue = booking.stream().map(b -> b.getTotalPrice())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return Optional.of(new ConcertDTO(concertId, concertTitle, totalSeats, seatsBooked, availableSeats, totalRevenue));
    }

    public Concert createConcert(Concert concert) {
        return concertRepository.save(concert);
    }

    public Optional<Concert> updateConcert(Long id, Concert updatedConcert) {
        return concertRepository.findById(id).map(existing -> {
            existing.setTitle(updatedConcert.getTitle());
            existing.setDate(updatedConcert.getDate());
            existing.setArtist(updatedConcert.getArtist());
            existing.setVenue(updatedConcert.getVenue());
            existing.setTotalSeats(updatedConcert.getTotalSeats());
            existing.setAvailableSeats(updatedConcert.getAvailableSeats());
            existing.setTicketPrice(updatedConcert.getTicketPrice());
            return concertRepository.save(existing);
        });
    }

    public boolean deleteConcert(Long id) {
        if (concertRepository.existsById(id)) {
            concertRepository.deleteById(id);
            return true;
        }
        return false;
    }


}
