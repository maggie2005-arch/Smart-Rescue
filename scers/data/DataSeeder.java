package scers.data;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;

import scers.common.DataAccessException;
import scers.dispatch.Ambulance;
import scers.dispatch.AmbulanceStatus;
import scers.dispatch.AmbulanceTeam;
import scers.emergency.Emergency;
import scers.emergency.EmergencyType;
import scers.emergency.Severity;
import scers.hospital.Hospital;
import scers.hospital.HospitalStaff;
import scers.hospital.Specialty;
import scers.location.Location;
import scers.user.EmergencyOperator;
import scers.user.Reporter;

/** Creates starter data the first time the system runs, if the data folder is empty. */
public final class DataSeeder {

    private DataSeeder() {
    }

    public static void seedIfEmpty(Path dataFolder) throws DataAccessException {
        if (Files.exists(dataFolder.resolve("users.csv"))) {
            return;
        }
        UserRepository users = new UserRepository(dataFolder.resolve("users.csv"));
        EmergencyOperator sarah = new EmergencyOperator("U-0001", "Sarah Ahmed", "01707 100200", "sarah",
                hash("sarah", "sarah123"), "OP001", "DAY");
        EmergencyOperator omar = new EmergencyOperator("U-0002", "Omar Hassan", "01707 100201", "omar",
                hash("omar", "omar123"), "OP002", "NIGHT");
        AmbulanceTeam alpha = new AmbulanceTeam("U-0003", "Team Alpha", "07700 900101", "alpha",
                hash("alpha", "alpha123"), "TEAM-A", List.of("Ali Mostafa", "Nour Salem"));
        AmbulanceTeam bravo = new AmbulanceTeam("U-0004", "Team Bravo", "07700 900102", "bravo",
                hash("bravo", "bravo123"), "TEAM-B", List.of("Karim Adel", "Mona Fathy"));
        AmbulanceTeam charlie = new AmbulanceTeam("U-0005", "Team Charlie", "07700 900103", "charlie",
                hash("charlie", "charlie123"), "TEAM-C", List.of("Youssef Nabil", "Hana Sami"));
        HospitalStaff city = new HospitalStaff("U-0006", "Laila Farouk", "01707 200300", "city",
                hash("city", "city123"), "HS001", "Bed Manager");
        HospitalStaff north = new HospitalStaff("U-0007", "James Carter", "01707 200301", "north",
                hash("north", "north123"), "HS002", "Emergency Coordinator");
        HospitalStaff mary = new HospitalStaff("U-0008", "Amira Khalil", "01707 200302", "stmary",
                hash("stmary", "stmary123"), "HS003", "Bed Manager");
        HospitalStaff river = new HospitalStaff("U-0009", "Peter Lewis", "01707 200303", "river",
                hash("river", "river123"), "HS004", "Duty Nurse");
        Reporter adam = new Reporter("R-0001", "Adam Wright", "07700 900555", "Witness");
        for (var user : List.of(sarah, omar, alpha, bravo, charlie, city, north, mary, river, adam)) {
            users.save(user);
        }

        HospitalRepository hospitals = new HospitalRepository(dataFolder.resolve("hospitals.csv"), users);
        Hospital cityGeneral = new Hospital("HOSP-01", "City General Hospital", 12, 6,
                EnumSet.of(Specialty.TRAUMA, Specialty.CARDIAC, Specialty.GENERAL),
                new Location("1 Hospital Road, City Centre", 51.7530, -0.2410));
        cityGeneral.employ(city);
        Hospital northside = new Hospital("HOSP-02", "Northside Trauma Centre", 8, 4,
                EnumSet.of(Specialty.TRAUMA, Specialty.BURNS, Specialty.GENERAL),
                new Location("40 North Avenue, North District", 51.7820, -0.2250));
        northside.employ(north);
        Hospital stMary = new Hospital("HOSP-03", "St Mary's Children's Hospital", 6, 3,
                EnumSet.of(Specialty.PAEDIATRIC, Specialty.GENERAL),
                new Location("7 Park Lane, East District", 51.7560, -0.2050));
        stMary.employ(mary);
        Hospital riverside = new Hospital("HOSP-04", "Riverside Cardiac Centre", 4, 2,
                EnumSet.of(Specialty.CARDIAC, Specialty.GENERAL),
                new Location("15 River Street, South District", 51.7260, -0.2450));
        riverside.employ(river);
        for (Hospital h : List.of(cityGeneral, northside, stMary, riverside)) {
            hospitals.save(h);
        }

        EmergencyRepository emergencies = new EmergencyRepository(dataFolder.resolve("emergencies.csv"), users);
        emergencies.save(new Emergency("INC-0001", adam, new Location("Junction 4, Ring Road", 51.7650, -0.2550),
                EmergencyType.ROAD_ACCIDENT, Severity.HIGH,
                "Two cars collided at the junction. Three people are injured, one is trapped.", 3));

        AmbulanceRepository ambulances = new AmbulanceRepository(dataFolder.resolve("ambulances.csv"), users, emergencies);
        ambulances.save(new Ambulance("AMB-01", "SR27 AMB", AmbulanceStatus.AVAILABLE, alpha, null));
        ambulances.save(new Ambulance("AMB-02", "SR27 BRV", AmbulanceStatus.AVAILABLE, bravo, null));
        ambulances.save(new Ambulance("AMB-03", "SR27 CHL", AmbulanceStatus.UNAVAILABLE, charlie, null));
    }

    private static String hash(String username, String password) {
        return scers.user.StaffUser.hashPassword(username, password);
    }
}
