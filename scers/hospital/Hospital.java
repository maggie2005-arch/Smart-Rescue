package scers.hospital;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import scers.common.ValidationException;
import scers.location.Location;

/** A hospital with its current beds, emergency capacity and specialties. */
public class Hospital {

    private final String hospitalId;
    private final String name;
    private int availableBeds;
    private int emergencyCapacity;
    private final Set<Specialty> specialties;
    private final Location location;
    private final List<HospitalStaff> staff = new ArrayList<>();

    public Hospital(String hospitalId, String name, int availableBeds, int emergencyCapacity,
                    Collection<Specialty> specialties, Location location) {
        this.hospitalId = hospitalId;
        this.name = name;
        this.availableBeds = availableBeds;
        this.emergencyCapacity = emergencyCapacity;
        this.specialties = specialties.isEmpty() ? EnumSet.noneOf(Specialty.class) : EnumSet.copyOf(specialties);
        this.location = location;
    }

    public void updateInformation(int beds, int capacity, Set<Specialty> newSpecialties) throws ValidationException {
        if (beds < 0 || capacity < 0) {
            throw new ValidationException("Beds and emergency capacity cannot be negative.");
        }
        if (newSpecialties == null || newSpecialties.isEmpty()) {
            throw new ValidationException("Select at least one specialty.");
        }
        availableBeds = beds;
        emergencyCapacity = capacity;
        specialties.clear();
        specialties.addAll(newSpecialties);
    }

    /** True if the hospital has room for this many emergency patients and offers the specialty (null = any). */
    public boolean canAccept(int patients, Specialty specialty) {
        return patients > 0 && availableBeds >= patients && emergencyCapacity >= patients
                && (specialty == null || specialties.contains(specialty));
    }

    /** Reserves beds as soon as a team selects this hospital, so two teams cannot take the same last bed. */
    public void reserveBeds(int count) throws ValidationException {
        if (!canAccept(count, null)) {
            throw new ValidationException(name + " no longer has room for " + count + " patient(s).");
        }
        availableBeds -= count;
        emergencyCapacity -= count;
    }

    public void employ(HospitalStaff member) {
        if (!staff.contains(member)) {
            staff.add(member);
        }
    }

    public boolean employs(HospitalStaff member) {
        return staff.contains(member);
    }

    public List<HospitalStaff> getStaff() {
        return new ArrayList<>(staff);
    }

    public String getHospitalId() {
        return hospitalId;
    }

    public String getName() {
        return name;
    }

    public int getAvailableBeds() {
        return availableBeds;
    }

    public int getEmergencyCapacity() {
        return emergencyCapacity;
    }

    public Set<Specialty> getSpecialties() {
        return EnumSet.copyOf(specialties.isEmpty() ? EnumSet.noneOf(Specialty.class) : specialties);
    }

    public Location getLocation() {
        return location;
    }

    @Override
    public String toString() {
        return name;
    }
}
