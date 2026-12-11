package scers.hospital;

import java.util.ArrayList;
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
    private final List<Hospital> hospitals;

    /** Loads the stored hospitals into this directory's list; the repository saves every change to file. */
    public HospitalDirectory(HospitalRepository repository) {
        this.repository = repository;
        this.hospitals = new ArrayList<>(repository.findAll());
    }

    /** Hospitals that can take the patients and offer the specialty, nearest first. */
    public List<Hospital> findSuitableHospitals(int patients, Specialty specialty, Location from) {
        return findSuitableHospitals(patients, specialty == null ? Set.of() : Set.of(specialty), from);
    }

    /** As above, for patients who between them need several specialties. */
    public List<Hospital> findSuitableHospitals(int patients, Collection<Specialty> specialties, Location from) {
        List<Hospital> suitable = new ArrayList<>();
        for (Hospital h : hospitals) {
            if (h.canAccept(patients, null) && specialties.stream().allMatch(s -> h.canAccept(patients, s))) {
                suitable.add(h);
            }
        }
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
        for (Hospital hospital : hospitals) {
            if (hospital.getHospitalId().equals(hospitalId)) {
                return hospital;
            }
        }
        throw new NotFoundException("Hospital", hospitalId);
    }

    public Hospital findHospitalForStaff(HospitalStaff member) throws NotFoundException {
        for (Hospital hospital : hospitals) {
            if (hospital.employs(member)) {
                return hospital;
            }
        }
        throw new NotFoundException(member.getName() + " is not linked to any hospital.");
    }

    public List<Hospital> getAllHospitals() {
        return new ArrayList<>(hospitals);
    }
}
