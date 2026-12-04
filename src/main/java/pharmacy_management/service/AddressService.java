package pharmacy_management.service;

import org.springframework.stereotype.Service;
import pharmacy_management.entity.address;
import pharmacy_management.repository.AddressRepository;

import java.util.List;
import java.util.Optional;

@Service
public class AddressService {

    private final AddressRepository addressRepository;

    public AddressService(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    public address createAddress(address newAddress) {
        return addressRepository.save(newAddress);
    }

    public List<address> getAllAddresses() {
        return addressRepository.findAll();
    }

    public Optional<address> getAddressById(String addressId) {
        return addressRepository.findById(addressId);
    }
}