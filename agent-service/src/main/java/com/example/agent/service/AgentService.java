package com.example.agent.service;
import com.example.agent.dto.CreateAgentRequest;
import com.example.agent.entity.*;
import com.example.agent.repository.AgentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class AgentService {
 private final AgentRepository repo;
 public AgentService(AgentRepository repo){this.repo=repo;}
 public Agent create(CreateAgentRequest r){return repo.save(new Agent(r.fullName(),r.email(),r.extension(),r.role(),r.status()));}
 public Agent get(String id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Agent not found: "+id));}
 public List<Agent> all(){return repo.findAll();}
 public Agent updateStatus(String id,AgentStatus status){Agent a=get(id);a.setStatus(status);return repo.save(a);}
}
