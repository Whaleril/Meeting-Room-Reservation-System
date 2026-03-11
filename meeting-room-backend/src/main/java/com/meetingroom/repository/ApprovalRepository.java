package com.meetingroom.repository;

import com.meetingroom.entity.Approval;
import com.meetingroom.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalRepository extends JpaRepository<Approval, Integer> {
    Optional<Approval> findByReservation(Reservation reservation);
    boolean existsByReservation(Reservation reservation);
    List<Approval> findByApprovalResultOrderByCreatedAtDesc(Boolean approvalResult);
    List<Approval> findByReservationReservationId(Integer reservationId);
}