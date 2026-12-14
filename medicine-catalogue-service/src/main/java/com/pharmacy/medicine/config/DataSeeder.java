package com.pharmacy.medicine.config;
import com.pharmacy.medicine.dto.MedicineRequest;
import com.pharmacy.medicine.repository.MedicineRepository;
import com.pharmacy.medicine.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final MedicineRepository repo;
    private final MedicineService service;

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        add("Panadol", "Panadol", "Paracetamol", "Pain and fever relief", "Tablet", "500mg", "Analgesic", "GSK", "UK");
        add("Amoxil", "Amoxil", "Amoxicillin", "Antibiotic for bacterial infections", "Capsule", "500mg", "Antibiotic", "GSK", "UK");
        add("Glucophage", "Glucophage", "Metformin", "Type 2 diabetes control", "Tablet", "500mg", "Antidiabetic", "Merck", "Germany");
        add("Lipitor", "Lipitor", "Atorvastatin", "Lowers cholesterol", "Tablet", "20mg", "Cardiovascular", "Pfizer", "USA");
        add("Ventolin", "Ventolin", "Salbutamol", "Relief of asthma symptoms", "Inhaler", "100mcg", "Respiratory", "GSK", "UK");
        add("Losec", "Losec", "Omeprazole", "Reduces stomach acid", "Capsule", "20mg", "Gastrointestinal", "AstraZeneca", "UK");
        add("Zyrtec", "Zyrtec", "Cetirizine", "Allergy relief", "Tablet", "10mg", "Antihistamine", "UCB", "Belgium");
        add("Paracetamol Syrup", "Calpol", "Paracetamol", "Paediatric fever relief", "Syrup", "120mg/5ml", "Analgesic", "Johnson & Johnson", "USA");
    }

    private void add(String name, String brand, String generic, String desc, String form, String strength,
                     String category, String maker, String country) {
        service.create(new MedicineRequest(name, brand, generic, desc, form, strength, category, maker, country));
    }
}
