package nl.pluralsight.stagepass.repository;

import nl.pluralsight.stagepass.model.Artist;
import nl.pluralsight.stagepass.model.Concert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtistRepository extends JpaRepository<Artist, Long> {

}
