package scers.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import scers.SmartRescueSystem;
import scers.common.NotFoundException;
import scers.hospital.Hospital;
import scers.hospital.HospitalDirectory;
import scers.hospital.HospitalStaff;
import scers.hospital.Specialty;

/** Where hospital staff keep beds, emergency capacity and specialties up to date. */
public class HospitalPortalUI extends StaffUI<HospitalStaff> {

    private static final long serialVersionUID = 1L;

    private final HospitalDirectory hospitalDirectory;
    private final Hospital hospital;

    private final JSpinner bedsSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 5000, 1));
    private final JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 5000, 1));
    private final Map<Specialty, JCheckBox> specialtyBoxes = new EnumMap<>(Specialty.class);

    public HospitalPortalUI(HospitalStaff staff, SmartRescueSystem system) throws NotFoundException {
        super("Hospital Portal", staff, system.getAuthenticationManager(), 520, 420);
        this.hospitalDirectory = system.getHospitalDirectory();
        this.hospital = hospitalDirectory.findHospitalForStaff(staff);

        JPanel specialties = new JPanel(new GridLayout(0, 2));
        for (Specialty specialty : Specialty.values()) {
            JCheckBox box = new JCheckBox(specialty.toString());
            specialtyBoxes.put(specialty, box);
            specialties.add(box);
        }

        JPanel fields = form(
                "Hospital", new JLabel(hospital.getName()),
                "Address", new JLabel(hospital.getLocation().getAddress()),
                "Available beds", bedsSpinner,
                "Emergency capacity", capacitySpinner,
                "Specialties", specialties);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(button("Undo changes", this::editHospitalInfo));
        buttons.add(button("Save", this::saveHospitalInfo));

        JPanel content = new JPanel(new BorderLayout());
        content.add(titled("Hospital information", fields), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContent(content);
        editHospitalInfo();
    }

    /** Loads the hospital's current information into the form. */
    public void editHospitalInfo() {
        bedsSpinner.setValue(hospital.getAvailableBeds());
        capacitySpinner.setValue(hospital.getEmergencyCapacity());
        Set<Specialty> offered = hospital.getSpecialties();
        specialtyBoxes.forEach((specialty, box) -> box.setSelected(offered.contains(specialty)));
    }

    public void saveHospitalInfo() {
        Set<Specialty> chosen = EnumSet.noneOf(Specialty.class);
        specialtyBoxes.forEach((specialty, box) -> {
            if (box.isSelected()) {
                chosen.add(specialty);
            }
        });
        perform(() -> hospitalDirectory.updateHospital(hospital.getHospitalId(), (Integer) bedsSpinner.getValue(),
                (Integer) capacitySpinner.getValue(), chosen), hospital.getName() + "'s information is saved.");
    }

    @Override
    protected void refresh() {
        editHospitalInfo();
    }
}
