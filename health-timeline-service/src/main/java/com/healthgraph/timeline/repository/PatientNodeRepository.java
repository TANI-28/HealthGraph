package com.healthgraph.timeline.repository;

import com.healthgraph.timeline.model.PatientNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientNodeRepository extends Neo4jRepository<PatientNode, Long> {
    Optional<PatientNode> findByPatientId(String patientId);

    @Query("MATCH (p:Patient {patientId: $patientId}) " +
           "OPTIONAL MATCH (p)-[r:HAS_RECORD]->(mr:MedicalRecord) " +
           "OPTIONAL MATCH (p)-[t:HAS_TIMELINE_EVENT]->(te:TimelineEvent) " +
           "OPTIONAL MATCH (p)-[d:HAS_DIAGNOSIS]->(diag:Diagnosis) " +
           "OPTIONAL MATCH (p)-[m:TAKES_MEDICATION]->(med:Medication) " +
           "RETURN p, collect(r), collect(mr), collect(t), collect(te), " +
           "collect(d), collect(diag), collect(m), collect(med)")
    Optional<PatientNode> findByPatientIdWithAll(String patientId);
}
