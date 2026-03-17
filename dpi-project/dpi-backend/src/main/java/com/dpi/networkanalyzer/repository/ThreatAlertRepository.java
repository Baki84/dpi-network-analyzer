package com.dpi.networkanalyzer.repository;

import com.dpi.networkanalyzer.model.ThreatAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ThreatAlertRepository extends JpaRepository<ThreatAlert, UUID>
{

}
