package scers.data;

import java.nio.file.Path;
import java.util.List;

import scers.common.DataAccessException;
import scers.dispatch.AmbulanceTeam;
import scers.hospital.HospitalStaff;
import scers.user.EmergencyOperator;
import scers.user.Reporter;
import scers.user.StaffUser;
import scers.user.User;

/** Stores reporters and staff accounts in users.csv. The role column says which subclass to create. */
public class UserRepository extends Repository<User> {

    public UserRepository(Path file) {
        super(file);
    }

    public StaffUser findByUsername(String name) {
        List<User> found = search(u -> u instanceof StaffUser && ((StaffUser) u).getUsername().equalsIgnoreCase(name));
        return found.isEmpty() ? null : (StaffUser) found.get(0);
    }

    /** Finds a user of the expected kind, for other repositories that refer to users by ID. */
    public <U extends User> U resolve(String userId, Class<U> type) throws DataAccessException {
        User user = findById(userId);
        if (!type.isInstance(user)) {
            throw new DataAccessException("unknown " + type.getSimpleName() + " '" + userId + "'.");
        }
        return type.cast(user);
    }

    @Override
    protected String idOf(User user) {
        return user.getUserId();
    }

    @Override
    protected String[] header() {
        return new String[] {"role", "userId", "name", "contactNumber", "username", "passwordHash", "detail1", "detail2"};
    }

    @Override
    protected String[] toFields(User user) {
        String username = "";
        String hash = "";
        if (user instanceof StaffUser) {
            StaffUser staff = (StaffUser) user;
            username = staff.getUsername();
            hash = staff.getPasswordHash();
        }
        String detail1 = "";
        String detail2 = "";
        if (user instanceof Reporter) {
            Reporter reporter = (Reporter) user;
            detail1 = reporter.getReporterType();
        } else if (user instanceof EmergencyOperator) {
            EmergencyOperator operator = (EmergencyOperator) user;
            detail1 = operator.getOperatorId();
            detail2 = operator.getShift();
        } else if (user instanceof AmbulanceTeam) {
            AmbulanceTeam team = (AmbulanceTeam) user;
            detail1 = team.getTeamId();
            detail2 = join(team.getMembers());
        } else if (user instanceof HospitalStaff) {
            HospitalStaff staff = (HospitalStaff) user;
            detail1 = staff.getStaffId();
            detail2 = staff.getJobTitle();
        }
        return new String[] {user.getRole(), user.getUserId(), user.getName(), user.getContactNumber(),
                username, hash, detail1, detail2};
    }

    @Override
    protected User fromFields(String[] f) throws DataAccessException {
        requireFields(f, 8);
        switch (f[0]) {
            case Reporter.ROLE:
                return new Reporter(f[1], f[2], f[3], f[6]);
            case EmergencyOperator.ROLE:
                return new EmergencyOperator(f[1], f[2], f[3], f[4], f[5], f[6], f[7]);
            case AmbulanceTeam.ROLE:
                return new AmbulanceTeam(f[1], f[2], f[3], f[4], f[5], f[6], split(f[7]));
            case HospitalStaff.ROLE:
                return new HospitalStaff(f[1], f[2], f[3], f[4], f[5], f[6], f[7]);
            default:
                throw new DataAccessException("unknown role '" + f[0] + "'.");
        }
    }
}
