package scers;

import java.nio.file.Path;

import scers.common.DataAccessException;
import scers.data.AmbulanceRepository;
import scers.data.DataSeeder;
import scers.data.EmergencyRepository;
import scers.data.HospitalRepository;
import scers.data.TransferRepository;
import scers.data.UserRepository;
import scers.dispatch.DispatchManager;
import scers.emergency.EmergencyManager;
import scers.hospital.HospitalDirectory;
import scers.transfer.TransferManager;
import scers.user.AuthenticationManager;

/**
 * Builds the data tier and logic tier once and gives the user interfaces
 * access to the logic-tier managers. User interfaces never see repositories.
 */
public class SmartRescueSystem {

    private final AuthenticationManager authenticationManager;
    private final EmergencyManager emergencyManager;
    private final DispatchManager dispatchManager;
    private final HospitalDirectory hospitalDirectory;
    private final TransferManager transferManager;

    private SmartRescueSystem(AuthenticationManager authenticationManager, EmergencyManager emergencyManager,
                              DispatchManager dispatchManager, HospitalDirectory hospitalDirectory,
                              TransferManager transferManager) {
        this.authenticationManager = authenticationManager;
        this.emergencyManager = emergencyManager;
        this.dispatchManager = dispatchManager;
        this.hospitalDirectory = hospitalDirectory;
        this.transferManager = transferManager;
    }

    /** Loads every data file. Files are loaded in dependency order because records refer to each other. */
    public static SmartRescueSystem load(Path dataFolder) throws DataAccessException {
        DataSeeder.seedIfEmpty(dataFolder);

        UserRepository users = new UserRepository(dataFolder.resolve("users.csv"));
        users.load();
        HospitalRepository hospitals = new HospitalRepository(dataFolder.resolve("hospitals.csv"), users);
        hospitals.load();
        EmergencyRepository emergencies = new EmergencyRepository(dataFolder.resolve("emergencies.csv"), users);
        emergencies.load();
        AmbulanceRepository ambulances = new AmbulanceRepository(dataFolder.resolve("ambulances.csv"), users,
                emergencies);
        ambulances.load();
        TransferRepository transfers = new TransferRepository(dataFolder.resolve("transfers.csv"),
                dataFolder.resolve("patients.csv"), emergencies, ambulances, hospitals);
        transfers.load();

        AuthenticationManager auth = new AuthenticationManager(users);
        EmergencyManager emergencyManager = new EmergencyManager(emergencies);
        DispatchManager dispatchManager = new DispatchManager(ambulances, emergencyManager);
        HospitalDirectory hospitalDirectory = new HospitalDirectory(hospitals);
        TransferManager transferManager = new TransferManager(transfers, emergencyManager, dispatchManager,
                hospitalDirectory);
        return new SmartRescueSystem(auth, emergencyManager, dispatchManager, hospitalDirectory, transferManager);
    }

    public AuthenticationManager getAuthenticationManager() {
        return authenticationManager;
    }

    public EmergencyManager getEmergencyManager() {
        return emergencyManager;
    }

    public DispatchManager getDispatchManager() {
        return dispatchManager;
    }

    public HospitalDirectory getHospitalDirectory() {
        return hospitalDirectory;
    }

    public TransferManager getTransferManager() {
        return transferManager;
    }
}
