package com.example.customer.service;
import com.example.customer.dto.CreateCustomerRequest;
import com.example.customer.entity.Customer;
import com.example.customer.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class CustomerService {
 private final CustomerRepository repo;
 public CustomerService(CustomerRepository repo){this.repo=repo;}
 public Customer create(CreateCustomerRequest r){return repo.save(new Customer(r.fullName(),r.phone(),r.email(),r.notes()));}
 public Customer get(String id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found: "+id));}
 public List<Customer> all(){return repo.findAll();}
}
