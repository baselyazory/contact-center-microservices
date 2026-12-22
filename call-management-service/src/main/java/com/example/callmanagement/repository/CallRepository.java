
package com.example.callmanagement.repository;

import com.example.callmanagement.entity.Call;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CallRepository extends JpaRepository<Call, Long> {

    List<Call> findByCustomerId(String customerId);

    List<Call> findByAgentId(String agentId);
}
