package scers.dispatch;

import java.util.ArrayList;
import java.util.List;

import scers.user.StaffUser;

/** The crew of one ambulance. The team signs in with one shared staff account. */
public class AmbulanceTeam extends StaffUser {

    public static final String ROLE = "AMBULANCE_TEAM";

    private final String teamId;
    private final List<String> memberNames;

    public AmbulanceTeam(String userId, String name, String contactNumber, String username, String passwordHash,
                         String teamId, List<String> memberNames) {
        super(userId, name, contactNumber, username, passwordHash);
        this.teamId = teamId;
        this.memberNames = new ArrayList<>(memberNames);
    }

    public String getTeamId() {
        return teamId;
    }

    public List<String> getMembers() {
        return new ArrayList<>(memberNames);
    }

    @Override
    public String getRole() {
        return ROLE;
    }
}
