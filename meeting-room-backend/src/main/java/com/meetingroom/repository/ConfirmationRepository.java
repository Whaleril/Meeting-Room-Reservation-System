package com.meetingroom.repository;

import com.meetingroom.entity.Confirmation;
import com.meetingroom.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ConfirmationRepository extends JpaRepository<Confirmation, Integer> {
    Optional<Confirmation> findByReservation(Reservation reservation);
    boolean existsByReservation(Reservation reservation);
}