package com.healthgraph.timeline.repository;

import com.healthgraph.timeline.model.MedicalRecordNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalRecordNodeRepository extends Neo4jRepository<MedicalRecordNode, Long> {
    Optional<MedicalRecordNode> findByRecordId(String recordId);
    List<MedicalRecordNode> findByPatientIdOrderByRecordDateDesc(String patientId);

    @Query("MATCH (p:Patient {patientId: $patientId})-[:HAS_RECORD]->(mr:MedicalRecord) " +
           "WHERE mr.recordType = $recordType " +
           "RETURN mr ORDER BY mr.recordDate DESC")
    List<MedicalRecordNode> findByPatientIdAndRecordType(String patientId, String recordType);

    @Query("MATCH (mr1:MedicalRecord {recordId: $recordId1})-[:RELATED_TO]->(mr2:MedicalRecord {recordId: $recordId2}) " +
           "RETURN count(*) > 0")
    boolean areRecordsRelated(String recordId1, String recordId2);
}
