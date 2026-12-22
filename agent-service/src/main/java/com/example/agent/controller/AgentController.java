package com.example.agent.controller;
import com.example.agent.dto.*;
import com.example.agent.entity.Agent;
import com.example.agent.service.AgentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/agents")
public class AgentController {
 private final AgentService service;
 public AgentController(AgentService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 public Agent create(@Valid @RequestBody CreateAgentRequest r){return service.create(r);}
 @GetMapping("/{id}") public Agent get(@PathVariable String id){return service.get(id);}
 @GetMapping public List<Agent> all(){return service.all();}
 @PatchMapping("/{id}/status") public Agent update(@PathVariable String id,@Valid @RequestBody UpdateAgentStatusRequest r){return service.updateStatus(id,r.status());}
}
