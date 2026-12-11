package scers.hospital;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import scers.common.DataAccessException;
import scers.common.NotFoundException;
import scers.common.ValidationException;
import scers.data.HospitalRepository;
import scers.location.Location;

/** Holds hospital information and finds hospitals that can take a group of patients. */
public class HospitalDirectory {

    private final HospitalRepository repository;

    public HospitalDirectory(HospitalRepository repository) {
        this.repository = repository;
    }

    /** Hospitals that can take the patients and offer the specialty, nearest first. */
    public List<Hospital> findSuitableHospitals(int patients, Specialty specialty, Location from) {
        return findSuitableHospitals(patients, specialty == null ? Set.of() : Set.of(specialty), from);
    }

    /** As above, for patients who between them need several specialties. */
    public List<Hospital> findSuitableHospitals(int patients, Collection<Specialty> specialties, Location from) {
        List<Hospital> suitable = repository.search(h -> h.canAccept(patients, null)
                && specialties.stream().allMatch(s -> h.canAccept(patients, s)));
        suitable.sort(Comparator.comparingDouble(h -> h.getLocation().distanceTo(from)));
        return suitable;
    }

    public void updateHospital(String hospitalId, int beds, int capacity, Set<Specialty> specialties)
            throws NotFoundException, ValidationException, DataAccessException {
        Hospital hospital = findHospital(hospitalId);
        hospital.updateInformation(beds, capacity, specialties);
        repository.save(hospital);
    }

    public void reserveBeds(String hospitalId, int count)
            throws NotFoundException, ValidationException, DataAccessException {
        Hospital hospital = findHospital(hospitalId);
        hospital.reserveBeds(count);
        repository.save(hospital);
    }

    public Hospital findHospital(String hospitalId) throws NotFoundException {
        Hospital hospital = repository.findById(hospitalId);
        if (hospital == null) {
            throw new NotFoundException("Hospital", hospitalId);
        }
        return hospital;
    }

    public Hospital findHospitalForStaff(HospitalStaff member) throws NotFoundException {
        List<Hospital> found = repository.search(h -> h.employs(member));
        if (found.isEmpty()) {
            throw new NotFoundException(member.getName() + " is not linked to any hospital.");
        }
        return found.get(0);
    }

    public List<Hospital> getAllHospitals() {
        return repository.findAll();
    }
}
