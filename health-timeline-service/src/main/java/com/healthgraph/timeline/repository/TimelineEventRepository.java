package com.healthgraph.timeline.repository;

import com.healthgraph.timeline.model.TimelineEvent;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimelineEventRepository extends Neo4jRepository<TimelineEvent, Long> {
    List<TimelineEvent> findByPatientIdOrderByEventDateDesc(String patientId);

    @Query("MATCH (te:TimelineEvent {patientId: $patientId}) " +
           "WHERE te.eventType = $eventType " +
           "RETURN te ORDER BY te.eventDate DESC")
    List<TimelineEvent> findByPatientIdAndEventType(String patientId, String eventType);

    @Query("MATCH (te:TimelineEvent {patientId: $patientId}) " +
           "WHERE te.severity >= $minSeverity " +
           "RETURN te ORDER BY te.eventDate DESC")
    List<TimelineEvent> findByPatientIdAndMinSeverity(String patientId, int minSeverity);
}
