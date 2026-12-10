package scers.data;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import scers.common.DataAccessException;
import scers.hospital.Hospital;
import scers.hospital.HospitalStaff;
import scers.hospital.Specialty;
import scers.location.Location;

/** Stores hospital information in hospitals.csv. */
public class HospitalRepository extends Repository<Hospital> {

    private final UserRepository users;

    public HospitalRepository(Path file, UserRepository users) {
        super(file);
        this.users = users;
    }

    @Override
    protected String idOf(Hospital hospital) {
        return hospital.getHospitalId();
    }

    @Override
    protected String[] header() {
        return new String[] {"hospitalId", "name", "availableBeds", "emergencyCapacity", "specialties",
                "address", "latitude", "longitude", "staffUserIds"};
    }

    @Override
    protected String[] toFields(Hospital h) {
        List<String> specialties = new ArrayList<>();
        for (Specialty s : h.getSpecialties()) {
            specialties.add(s.name());
        }
        List<String> staff = new ArrayList<>();
        for (HospitalStaff member : h.getStaff()) {
            staff.add(member.getUserId());
        }
        Location loc = h.getLocation();
        return new String[] {h.getHospitalId(), h.getName(), String.valueOf(h.getAvailableBeds()),
                String.valueOf(h.getEmergencyCapacity()), join(specialties), loc.getAddress(),
                String.valueOf(loc.getLatitude()), String.valueOf(loc.getLongitude()), join(staff)};
    }

    @Override
    protected Hospital fromFields(String[] f) throws DataAccessException {
        requireFields(f, 9);
        Set<Specialty> specialties = EnumSet.noneOf(Specialty.class);
        for (String s : split(f[4])) {
            specialties.add(Specialty.valueOf(s));
        }
        Hospital hospital = new Hospital(f[0], f[1], Integer.parseInt(f[2]), Integer.parseInt(f[3]), specialties,
                new Location(f[5], Double.parseDouble(f[6]), Double.parseDouble(f[7])));
        for (String userId : split(f[8])) {
            hospital.employ(users.resolve(userId, HospitalStaff.class));
        }
        return hospital;
    }
}
