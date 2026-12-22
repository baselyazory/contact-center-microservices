package com.example.customer.controller;
import com.example.customer.dto.CreateCustomerRequest;
import com.example.customer.entity.Customer;
import com.example.customer.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/customers")
public class CustomerController {
 private final CustomerService service;
 public CustomerController(CustomerService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 public Customer create(@Valid @RequestBody CreateCustomerRequest r){return service.create(r);}
 @GetMapping("/{id}") public Customer get(@PathVariable String id){return service.get(id);}
 @GetMapping public List<Customer> all(){return service.all();}
}
