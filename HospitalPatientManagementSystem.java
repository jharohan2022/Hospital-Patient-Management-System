package com.mycompany.hospitalpatientmanagementsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.time.*;
import java.time.format.*;
import java.io.*;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;
import java.io.IOException;

// Patient class
class Patient implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id, name, contact;
    private int age;
    public Patient(String id, String name, int age, String contact) {
        this.id = id; this.name = name; this.age = age; this.contact = contact;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String toString() {
        return "ID: " + id + ", Name: " + name + ", Age: " + age + ", Contact: " + contact;
    }
}

class Doctor implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id, name, specialty;
    public Doctor(String id, String name, String specialty) {
        this.id = id; this.name = name; this.specialty = specialty;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String toString() {
        return "ID: " + id + ", Name: " + name + ", Specialty: " + specialty;
    }
}

class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id, notes;
    private final Patient patient;
    private final Doctor doctor;
    private LocalDateTime dateTime;
    public Appointment(String id, Patient patient, Doctor doctor, LocalDateTime dateTime, String notes) {
        this.id = id; this.patient = patient; this.doctor = doctor; this.dateTime = dateTime; this.notes = notes;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return "ID: " + id + ", Patient: " + patient.getName() + ", Doctor: " + doctor.getName() + ", DateTime: " + dateTime.format(formatter) + ", Notes: " + notes;
    }
}

// Patient dialog form - unchanged
class PatientFormDialog extends JDialog {
    private JTextField idField, nameField, ageField, contactField;
    private boolean submitted = false;
    public PatientFormDialog(Frame parent, String title, Patient prefill, boolean idEditable) {
        super(parent, title, true);
        setLayout(new GridLayout(5, 2, 8, 8));
        add(new JLabel("Patient ID:")); idField = new JTextField(); add(idField);
        add(new JLabel("Name:")); nameField = new JTextField(); add(nameField);
        add(new JLabel("Age:")); ageField = new JTextField(); add(ageField);
        add(new JLabel("Contact:")); contactField = new JTextField(); add(contactField);
        JButton okBtn = new JButton("OK"), cancelBtn = new JButton("Cancel"); add(okBtn); add(cancelBtn);
        okBtn.addActionListener(e -> { submitted = true; setVisible(false); }); cancelBtn.addActionListener(e -> setVisible(false));
        if (prefill != null) {
            idField.setText(prefill.getId()); idField.setEditable(idEditable);
            nameField.setText(prefill.getName()); ageField.setText("" + prefill.getAge()); contactField.setText(prefill.getContact());
        }
        pack(); setLocationRelativeTo(parent);
    }
    public boolean isSubmitted() { return submitted; }
    public String getPatientId() { return idField.getText().trim(); }
    public String getName() { return nameField.getText().trim(); }
    public int getAge() { return Integer.parseInt(ageField.getText().trim()); }
    public String getContact() { return contactField.getText().trim(); }
}

// Doctor dialog form - unchanged
class DoctorFormDialog extends JDialog {
    private JTextField idField, nameField, specialtyField;
    private boolean submitted = false;
    public DoctorFormDialog(Frame parent, String title, Doctor prefill, boolean idEditable) {
        super(parent, title, true);
        setLayout(new GridLayout(4, 2, 8, 8));
        add(new JLabel("Doctor ID:")); idField = new JTextField(); add(idField);
        add(new JLabel("Name:")); nameField = new JTextField(); add(nameField);
        add(new JLabel("Specialty:")); specialtyField = new JTextField(); add(specialtyField);
        JButton okBtn = new JButton("OK"), cancelBtn = new JButton("Cancel"); add(okBtn); add(cancelBtn);
        okBtn.addActionListener(e -> { submitted = true; setVisible(false); }); cancelBtn.addActionListener(e -> setVisible(false));
        if (prefill != null) {
            idField.setText(prefill.getId()); idField.setEditable(idEditable);
            nameField.setText(prefill.getName()); specialtyField.setText(prefill.getSpecialty());
        }
        pack(); setLocationRelativeTo(parent);
    }
    public boolean isSubmitted() { return submitted; }
    public String getDoctorId() { return idField.getText().trim(); }
    public String getName() { return nameField.getText().trim(); }
    public String getSpecialty() { return specialtyField.getText().trim(); }
}

// Appointment dialog form - now uses JSpinner for date/time
class AppointmentFormDialog extends JDialog {
    private JTextField idField, notesField;
    private JComboBox<String> patientCombo, doctorCombo;
    private JSpinner dateTimeSpinner;
    private boolean submitted = false;
    public AppointmentFormDialog(Frame parent, String title, List<Patient> patientList, Map<String, Doctor> doctorMap) {
        super(parent, title, true);
        setLayout(new GridLayout(6, 2, 8, 8));
        add(new JLabel("Appointment ID:")); idField = new JTextField(); add(idField);
        add(new JLabel("Patient:")); patientCombo = new JComboBox<>(); for (Patient p : patientList) patientCombo.addItem(p.getId() + " - " + p.getName()); add(patientCombo);
        add(new JLabel("Doctor:")); doctorCombo = new JComboBox<>(); for (Doctor d : doctorMap.values()) doctorCombo.addItem(d.getId() + " - " + d.getName()); add(doctorCombo);
        add(new JLabel("Date & Time:"));
        SpinnerDateModel model = new SpinnerDateModel(new Date(), null, null, Calendar.MINUTE);
        dateTimeSpinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateTimeSpinner, "yyyy-MM-dd HH:mm");
        dateTimeSpinner.setEditor(editor); add(dateTimeSpinner);
        add(new JLabel("Notes:")); notesField = new JTextField(); add(notesField);
        JButton okBtn = new JButton("OK"), cancelBtn = new JButton("Cancel"); add(okBtn); add(cancelBtn);
        okBtn.addActionListener(e -> { submitted = true; setVisible(false); }); cancelBtn.addActionListener(e -> setVisible(false));
        pack(); setLocationRelativeTo(parent);
    }
    public boolean isSubmitted() { return submitted; }
    public String getAppointmentId() { return idField.getText().trim(); }
    public String getPatientId() { String item = (String) patientCombo.getSelectedItem(); return item == null ? "" : item.split(" - ")[0]; }
    public String getDoctorId() { String item = (String) doctorCombo.getSelectedItem(); return item == null ? "" : item.split(" - ")[0]; }
    public LocalDateTime getDateTime() {
        Date date = (Date) dateTimeSpinner.getValue();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
    public String getNotes() { return notesField.getText().trim(); }
}

// Dialog for rescheduling an appointment (date/time picker only)
class RescheduleDialog extends JDialog {
    private JSpinner dateTimeSpinner;
    private boolean submitted = false;
    public RescheduleDialog(Frame parent, LocalDateTime originalDateTime) {
        super(parent, "Reschedule Appointment", true);
        setLayout(new GridLayout(2, 2, 8, 8));
        add(new JLabel("New Date & Time:"));
        SpinnerDateModel model = new SpinnerDateModel(Date.from(originalDateTime.atZone(ZoneId.systemDefault()).toInstant()), null, null, Calendar.MINUTE);
        dateTimeSpinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateTimeSpinner, "yyyy-MM-dd HH:mm");
        dateTimeSpinner.setEditor(editor); add(dateTimeSpinner);
        JButton okBtn = new JButton("OK"), cancelBtn = new JButton("Cancel"); add(okBtn); add(cancelBtn);
        okBtn.addActionListener(e -> { submitted = true; setVisible(false); }); cancelBtn.addActionListener(e -> setVisible(false));
        pack(); setLocationRelativeTo(parent);
    }
    public boolean isSubmitted() { return submitted; }
    public LocalDateTime getDateTime() {
        Date date = (Date) dateTimeSpinner.getValue();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}

public class HospitalPatientManagementSystem extends JFrame {
    private final List<Patient> patients = new ArrayList<>();
    private final Map<String, Doctor> doctors = new HashMap<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final JTable patientTable;
    private final JTable doctorTable;
    private final JTable appointmentTable;
    private final DefaultTableModel patientModel;
    private final DefaultTableModel doctorModel;
    private final DefaultTableModel appointmentModel;

    private static final String PATIENTS_FILE = "patients.ser";
    private static final String DOCTORS_FILE = "doctors.ser";
    private static final String APPOINTMENTS_FILE = "appointments.ser";

    public HospitalPatientManagementSystem() {
        setTitle("Hospital Patient Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();

        // Patients tab
        JPanel patientPanel = new JPanel(new BorderLayout());
        patientModel = new DefaultTableModel(new String[]{"ID", "Name", "Age", "Contact"}, 0);
        patientTable = new JTable(patientModel);
        JScrollPane patientScroll = new JScrollPane(patientTable);
        patientPanel.add(patientScroll, BorderLayout.CENTER);
        JPanel patientButtons = new JPanel();
        JButton addPatientBtn = new JButton("Add Patient");
        JButton updatePatientBtn = new JButton("Update Patient");
        JButton deletePatientBtn = new JButton("Delete Patient");
        patientButtons.add(addPatientBtn);
        patientButtons.add(updatePatientBtn);
        patientButtons.add(deletePatientBtn);
        patientPanel.add(patientButtons, BorderLayout.SOUTH);
        tabbedPane.addTab("Patients", patientPanel);

        // Doctors tab
        JPanel doctorPanel = new JPanel(new BorderLayout());
        doctorModel = new DefaultTableModel(new String[]{"ID", "Name", "Specialty"}, 0);
        doctorTable = new JTable(doctorModel);
        JScrollPane doctorScroll = new JScrollPane(doctorTable);
        doctorPanel.add(doctorScroll, BorderLayout.CENTER);
        JPanel doctorButtons = new JPanel();
        JButton addDoctorBtn = new JButton("Add Doctor");
        JButton updateDoctorBtn = new JButton("Update Doctor");
        JButton deleteDoctorBtn = new JButton("Delete Doctor");
        doctorButtons.add(addDoctorBtn);
        doctorButtons.add(updateDoctorBtn);
        doctorButtons.add(deleteDoctorBtn);
        doctorPanel.add(doctorButtons, BorderLayout.SOUTH);
        tabbedPane.addTab("Doctors", doctorPanel);

        // Appointments tab
        JPanel appointmentPanel = new JPanel(new BorderLayout());
        appointmentModel = new DefaultTableModel(new String[]{"ID", "Patient", "Doctor", "DateTime", "Notes"}, 0);
        appointmentTable = new JTable(appointmentModel);
        JScrollPane appointmentScroll = new JScrollPane(appointmentTable);
        appointmentPanel.add(appointmentScroll, BorderLayout.CENTER);
        JPanel appointmentButtons = new JPanel();
        JButton bookAppointmentBtn = new JButton("Book Appointment");
        JButton rescheduleAppointmentBtn = new JButton("Reschedule Appointment");
        JButton cancelAppointmentBtn = new JButton("Cancel Appointment");
        JButton printAppointmentBtn = new JButton("Print Appointment");
        appointmentButtons.add(bookAppointmentBtn);
        appointmentButtons.add(rescheduleAppointmentBtn);
        appointmentButtons.add(cancelAppointmentBtn);
        appointmentButtons.add(printAppointmentBtn);
        appointmentPanel.add(appointmentButtons, BorderLayout.SOUTH);
        tabbedPane.addTab("Appointments", appointmentPanel);

        add(tabbedPane, BorderLayout.CENTER);

        addPatientBtn.addActionListener(e -> addPatient());
        updatePatientBtn.addActionListener(e -> updatePatient());
        deletePatientBtn.addActionListener(e -> deletePatient());
        addDoctorBtn.addActionListener(e -> addDoctor());
        updateDoctorBtn.addActionListener(e -> updateDoctor());
        deleteDoctorBtn.addActionListener(e -> deleteDoctor());
        bookAppointmentBtn.addActionListener(e -> bookAppointment());
        rescheduleAppointmentBtn.addActionListener(e -> rescheduleAppointment());
        cancelAppointmentBtn.addActionListener(e -> cancelAppointment());
        printAppointmentBtn.addActionListener(e -> printAppointment());

        loadData();
        refreshTables();
    }

    private void addPatient() {
        PatientFormDialog form = new PatientFormDialog(this, "Add Patient", null, true);
        form.setVisible(true);
        if (form.isSubmitted()) {
            try {
                patients.add(new Patient(form.getPatientId(), form.getName(), form.getAge(), form.getContact()));
                saveData();
                refreshTables();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid age input.");
            }
        }
    }

    private void updatePatient() {
        int row = patientTable.getSelectedRow();
        if (row >= 0) {
            Patient p = patients.get(row);
            PatientFormDialog form = new PatientFormDialog(this, "Update Patient", p, false);
            form.setVisible(true);
            if (form.isSubmitted()) {
                try {
                    p.setName(form.getName());
                    p.setAge(form.getAge());
                    p.setContact(form.getContact());
                    saveData();
                    refreshTables();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid age input.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Select a patient to update.");
        }
    }

    private void deletePatient() {
        int row = patientTable.getSelectedRow();
        if (row >= 0) {
            patients.remove(row);
            saveData();
            refreshTables();
        } else {
            JOptionPane.showMessageDialog(this, "Select a patient to delete.");
        }
    }

    private void addDoctor() {
        DoctorFormDialog form = new DoctorFormDialog(this, "Add Doctor", null, true);
        form.setVisible(true);
        if (form.isSubmitted()) {
            doctors.put(form.getDoctorId(), new Doctor(form.getDoctorId(), form.getName(), form.getSpecialty()));
            saveData();
            refreshTables();
        }
    }

    private void updateDoctor() {
        int row = doctorTable.getSelectedRow();
        if (row >= 0) {
            String id = (String) doctorModel.getValueAt(row, 0);
            Doctor d = doctors.get(id);
            if (d != null) {
                DoctorFormDialog form = new DoctorFormDialog(this, "Update Doctor", d, false);
                form.setVisible(true);
                if (form.isSubmitted()) {
                    d.setName(form.getName());
                    d.setSpecialty(form.getSpecialty());
                    saveData();
                    refreshTables();
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Select a doctor to update.");
        }
    }

    private void deleteDoctor() {
        int row = doctorTable.getSelectedRow();
        if (row >= 0) {
            String id = (String) doctorModel.getValueAt(row, 0);
            doctors.remove(id);
            saveData();
            refreshTables();
        } else {
            JOptionPane.showMessageDialog(this, "Select a doctor to delete.");
        }
    }

    private void bookAppointment() {
        if (patients.isEmpty() || doctors.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add at least one patient and doctor before booking.");
            return;
        }
        AppointmentFormDialog form = new AppointmentFormDialog(this, "Book Appointment", patients, doctors);
        form.setVisible(true);
        if (form.isSubmitted()) {
            String id = form.getAppointmentId();
            String patientId = form.getPatientId();
            String doctorId = form.getDoctorId();
            LocalDateTime dateTime = form.getDateTime();
            String notes = form.getNotes();
            Patient patient = patients.stream().filter(p -> p.getId().equals(patientId)).findFirst().orElse(null);
            Doctor doctor = doctors.get(doctorId);
            if (patient != null && doctor != null) {
                appointments.add(new Appointment(id, patient, doctor, dateTime, notes));
                saveData();
                refreshTables();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid patient or doctor ID.");
            }
        }
    }

    private void rescheduleAppointment() {
        int row = appointmentTable.getSelectedRow();
        if (row >= 0) {
            Appointment appointment = appointments.get(row);
            RescheduleDialog dialog = new RescheduleDialog(this, appointment.getDateTime());
            dialog.setVisible(true);
            if (dialog.isSubmitted()) {
                appointment.setDateTime(dialog.getDateTime());
                saveData();
                refreshTables();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Select an appointment to reschedule.");
        }
    }

    private void cancelAppointment() {
        int row = appointmentTable.getSelectedRow();
        if (row >= 0) {
            appointments.remove(row);
            saveData();
            refreshTables();
        } else {
            JOptionPane.showMessageDialog(this, "Select an appointment to cancel.");
        }
    }

    private void printAppointment() {
        int row = appointmentTable.getSelectedRow();
        if (row >= 0) {
            Appointment appointment = appointments.get(row);
            try {
                Document document = new Document();
                PdfWriter.getInstance(document, new FileOutputStream("appointment_" + appointment.getId() + ".pdf"));
                document.open();
                document.add(new Paragraph("Appointment Details"));
                document.add(new Paragraph("ID: " + appointment.getId()));
                document.add(new Paragraph("Patient: " + appointment.getPatient().getName()));
                document.add(new Paragraph("Doctor: " + appointment.getDoctor().getName()));
                document.add(new Paragraph("Date & Time: " + appointment.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));
                document.add(new Paragraph("Notes: " + appointment.getNotes()));
                document.close();
                JOptionPane.showMessageDialog(this, "Appointment printed as PDF.");
            } catch (DocumentException | IOException e) {
                JOptionPane.showMessageDialog(this, "Error generating PDF: " + e.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, "Select an appointment to print.");
        }
    }

    private void refreshTables() {
        patientModel.setRowCount(0);
        for (Patient p : patients)
            patientModel.addRow(new Object[]{p.getId(), p.getName(), p.getAge(), p.getContact()});
        doctorModel.setRowCount(0);
        for (Doctor d : doctors.values())
            doctorModel.addRow(new Object[]{d.getId(), d.getName(), d.getSpecialty()});
        appointmentModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Appointment a : appointments)
            appointmentModel.addRow(new Object[]{a.getId(), a.getPatient().getName(), a.getDoctor().getName(), a.getDateTime().format(formatter), a.getNotes()});
    }

    private void saveData() {
        try (ObjectOutputStream patientOut = new ObjectOutputStream(new FileOutputStream(PATIENTS_FILE));
             ObjectOutputStream doctorOut = new ObjectOutputStream(new FileOutputStream(DOCTORS_FILE));
             ObjectOutputStream appointmentOut = new ObjectOutputStream(new FileOutputStream(APPOINTMENTS_FILE))) {
            patientOut.writeObject(patients);
            doctorOut.writeObject(doctors);
            appointmentOut.writeObject(appointments);
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        try (ObjectInputStream patientIn = new ObjectInputStream(new FileInputStream(PATIENTS_FILE));
             ObjectInputStream doctorIn = new ObjectInputStream(new FileInputStream(DOCTORS_FILE));
             ObjectInputStream appointmentIn = new ObjectInputStream(new FileInputStream(APPOINTMENTS_FILE))) {
            List<Patient> loadedPatients = (List<Patient>) patientIn.readObject();
            Map<String, Doctor> loadedDoctors = (Map<String, Doctor>) doctorIn.readObject();
            List<Appointment> loadedAppointments = (List<Appointment>) appointmentIn.readObject();
            patients.clear(); patients.addAll(loadedPatients);
            doctors.clear(); doctors.putAll(loadedDoctors);
            appointments.clear(); appointments.addAll(loadedAppointments);
            refreshTables();
        } catch (FileNotFoundException e) {} // ignore on first run
        catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new HospitalPatientManagementSystem().setVisible(true);
        });
    }
}
