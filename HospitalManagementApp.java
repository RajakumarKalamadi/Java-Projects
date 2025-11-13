package Constructors;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class HospitalManagementApp {
    public static void main(String[] args) {
        Hospital hospital = new Hospital("CityCare Hospital", "MG Road, Bengaluru");
        ConsoleUI ui = new ConsoleUI(hospital);
        ui.start();
    }
}


class Patient {
    private static int COUNTER = 1000;
    private final String id;
    private String name;
    private int age;
    private String gender;
    private String phone;
    private String medicalHistory = ""; 

    public Patient(String name, int age, String gender, String phone) {
        this.id = "P" + (++COUNTER);
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getPhone() { return phone; }
    public String getMedicalHistory() { return medicalHistory; }

    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %d | %s | %s", id, name, age, gender, phone);
    }
}

class Doctor {
    private static int COUNTER = 200;
    private final String id;
    private String name;
    private String specialization;
    private String phone;
    private List<Patient> patients = new ArrayList<>();

    public Doctor(String name, String specialization, String phone) {
        this.id = "D" + (++COUNTER);
        this.name = name;
        this.specialization = specialization;
        this.phone = phone;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public String getPhone() { return phone; }
    public List<Patient> getPatients() { return patients; }

    public void addPatient(Patient p) {
        if (!patients.contains(p)) patients.add(p);
    }

    @Override
    public String toString() {
        return String.format("%s | Dr. %s | %s | %s", id, name, specialization, phone);
    }
}

class Appointment {
    private static int COUNTER = 5000;
    private final String id;
    private final Patient patient;
    private final Doctor doctor;
    private final LocalDateTime dateTime;
    private String notes = "";

    public Appointment(Patient patient, Doctor doctor, LocalDateTime dateTime) {
        this.id = "A" + (++COUNTER);
        this.patient = patient;
        this.doctor = doctor;
        this.dateTime = dateTime;
    }

    public String getId() { return id; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("%s | %s | %s | %s | %s", id, dateTime.format(f), doctor.getName(), patient.getName(), notes);
    }
}

class Hospital {
    private String name;
    private String address;
    private Map<String, Patient> patients = new HashMap<>();
    private Map<String, Doctor> doctors = new HashMap<>();
    private Map<String, Appointment> appointments = new HashMap<>();

    public Hospital(String name, String address) {
        this.name = name;
        this.address = address;
    }


    public String getName() { return name; }
    public String getAddress() { return address; }


    public void addPatient(Patient p) { patients.put(p.getId(), p); }
    public Patient getPatientById(String id) { return patients.get(id); }
    public Collection<Patient> getAllPatients() { return patients.values(); }


    public void addDoctor(Doctor d) { doctors.put(d.getId(), d); }
    public Doctor getDoctorById(String id) { return doctors.get(id); }
    public Collection<Doctor> getAllDoctors() { return doctors.values(); }


    public void addAppointment(Appointment a) {
        appointments.put(a.getId(), a);
        a.getDoctor().addPatient(a.getPatient());
    }
    public Appointment getAppointmentById(String id) { return appointments.get(id); }
    public Collection<Appointment> getAllAppointments() { return appointments.values(); }
    public List<Appointment> getAppointmentsForDoctor(String doctorId) {
        List<Appointment> list = new ArrayList<>();
        for (Appointment a : appointments.values()) {
            if (a.getDoctor().getId().equals(doctorId)) list.add(a);
        }
        list.sort(Comparator.comparing(Appointment::getDateTime));
        return list;
    }
}


class ConsoleUI {
    private final Hospital hospital;
    private final Scanner sc = new Scanner(System.in);
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ConsoleUI(Hospital hospital) {
        this.hospital = hospital;
    }

    public void start() {
        println("Welcome to " + hospital.getName() + " - Hospital Management System");
        boolean running = true;
        while (running) {
            showMainMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> createPatient();
                case "2" -> createDoctor();
                case "3" -> bookAppointment();
                case "4" -> viewAppointments();
                case "5" -> doctorMenu();
                case "6" -> listPatients();
                case "7" -> listDoctors();
                case "0" -> { running = false; println("Goodbye!"); }
                default -> println("Invalid option. Try again.");
            }
        }
    }

    private void showMainMenu() {
        println("\nMain Menu:");
        println("1. Register new Patient");
        println("2. Register new Doctor");
        println("3. Book Appointment");
        println("4. View All Appointments");
        println("5. Doctor login (view/manage patients)");
        println("6. List all Patients");
        println("7. List all Doctors");
        println("0. Exit");
        print("Choose => ");
    }

    private void createPatient() {
        println("\n-- Register Patient --");
        print("Name: "); String name = sc.nextLine().trim();
        print("Age: "); int age = readInt();
        print("Gender: "); String gender = sc.nextLine().trim();
        print("Phone: "); String phone = sc.nextLine().trim();
        Patient p = new Patient(name, age, gender, phone);
        hospital.addPatient(p);
        println("Patient registered: " + p);
    }

    private void createDoctor() {
        println("\n-- Register Doctor --");
        print("Name: "); String name = sc.nextLine().trim();
        print("Specialization: "); String spec = sc.nextLine().trim();
        print("Phone: "); String phone = sc.nextLine().trim();
        Doctor d = new Doctor(name, spec, phone);
        hospital.addDoctor(d);
        println("Doctor registered: " + d);
    }

    private void bookAppointment() {
        println("\n-- Book Appointment --");
        listDoctorsBrief();
        print("Enter Doctor ID: "); String did = sc.nextLine().trim();
        Doctor doc = hospital.getDoctorById(did);
        if (doc == null) { println("Doctor not found."); return; }

        listPatientsBrief();
        print("Enter Patient ID (or type NEW to register new patient): "); String pid = sc.nextLine().trim();
        Patient pat = null;
        if (pid.equalsIgnoreCase("NEW")) {
            createPatient();
            pat = hospital.getAllPatients().stream().max(Comparator.comparing(Patient::getId)).orElse(null);
        } else {
            pat = hospital.getPatientById(pid);
        }
        if (pat == null) { println("Patient not found."); return; }

        print("Enter appointment date/time (yyyy-MM-dd HH:mm) e.g. 2025-11-15 14:30: ");
        String dt = sc.nextLine().trim();
        LocalDateTime dateTime;
        try {
            dateTime = LocalDateTime.parse(dt, dateFormatter);
        } catch (Exception e) {
            println("Invalid date/time format."); return;
        }

        Appointment a = new Appointment(pat, doc, dateTime);
        hospital.addAppointment(a);
        println("Appointment created: " + a);
    }

    private void viewAppointments() {
        println("\n-- All Appointments --");
        List<Appointment> all = new ArrayList<>(hospital.getAllAppointments());
        all.sort(Comparator.comparing(Appointment::getDateTime));
        if (all.isEmpty()) { println("No appointments."); return; }
        for (Appointment a : all) println(a.toString());
    }

    private void doctorMenu() {
        println("\n-- Doctor Login --");
        print("Enter Doctor ID: "); String did = sc.nextLine().trim();
        Doctor doc = hospital.getDoctorById(did);
        if (doc == null) { println("Doctor not found."); return; }
        boolean back = false;
        while (!back) {
            println("\nDr. " + doc.getName() + " Menu:");
            println("1. View my patients");
            println("2. View my appointments");
            println("3. Update patient medical history");
            println("0. Back");
            print("Choose => ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1" -> viewDoctorPatients(doc);
                case "2" -> viewDoctorAppointments(doc);
                case "3" -> updatePatientHistory(doc);
                case "0" -> back = true;
                default -> println("Invalid option.");
            }
        }
    }

    private void viewDoctorPatients(Doctor doc) {
        println("\n-- Patients of Dr. " + doc.getName() + " --");
        List<Patient> ps = doc.getPatients();
        if (ps.isEmpty()) { println("No patients yet."); return; }
        for (Patient p : ps) println(p.toString() + " | History: " + p.getMedicalHistory());
    }

    private void viewDoctorAppointments(Doctor doc) {
        println("\n-- Appointments for Dr. " + doc.getName() + " --");
        List<Appointment> aps = hospital.getAppointmentsForDoctor(doc.getId());
        if (aps.isEmpty()) { println("No appointments."); return; }
        for (Appointment a : aps) println(a.toString());
    }

    private void updatePatientHistory(Doctor doc) {
        viewDoctorPatients(doc);
        print("Enter Patient ID to update: "); String pid = sc.nextLine().trim();
        Patient p = hospital.getPatientById(pid);
        if (p == null) { println("Patient not found."); return; }
        print("Enter notes to append to medical history: ");
        String notes = sc.nextLine().trim();
        String existing = p.getMedicalHistory();
        p.setMedicalHistory(existing + (existing.isEmpty() ? "" : "\n") + "[Dr." + doc.getName() + "] " + notes);
        println("Updated patient history for " + p.getName());
    }

    private void listPatients() {
        println("\n-- All Patients --");
        for (Patient p : hospital.getAllPatients()) println(p.toString());
    }

    private void listDoctors() {
        println("\n-- All Doctors --");
        for (Doctor d : hospital.getAllDoctors()) println(d.toString());
    }

    private void listDoctorsBrief() {
        println("Available Doctors:");
        for (Doctor d : hospital.getAllDoctors()) println(d.getId() + " - Dr. " + d.getName() + " (" + d.getSpecialization() + ")");
    }

    private void listPatientsBrief() {
        println("Registered Patients:");
        for (Patient p : hospital.getAllPatients()) println(p.getId() + " - " + p.getName());
    }

    private int readInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (Exception e) { return 0; }
    }

    private void println(String s) { System.out.println(s); }
    private void print(String s) { System.out.print(s); }
}



