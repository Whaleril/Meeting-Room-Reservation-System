package com.meetingroom.repository;

import com.meetingroom.entity.MeetingRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MeetingRoomRepository extends JpaRepository<MeetingRoom, Integer> {

    List<MeetingRoom> findByIsAvailableTrue();

    @Query("SELECT mr FROM MeetingRoom mr WHERE mr.isAvailable = true AND mr.capacity >= :minCapacity " +
            "AND mr.roomId NOT IN (" +
            "SELECT r.meetingRoom.roomId FROM Reservation r WHERE " +
            "r.status IN (0, 1) " +  // PENDING, APPROVED
            "AND r.reservationDate = :date " +
            "AND ((r.startTime < :endTime AND r.endTime > :startTime))" +
            ")")
    List<MeetingRoom> findAvailableRooms(@Param("date") LocalDate date,
                                         @Param("startTime") LocalTime startTime,
                                         @Param("endTime") LocalTime endTime,
                                         @Param("minCapacity") Integer minCapacity);

    boolean existsByRoomNumber(String roomNumber);
    boolean existsByRoomNumberAndRoomIdNot(String roomNumber, Integer roomId);

    Optional<MeetingRoom> findByRoomNumber(String roomNumber);

    List<MeetingRoom> findByBuildingAndCapacityGreaterThanEqualAndIsAvailableTrue(String building, Integer capacity);

    List<MeetingRoom> findByCapacityGreaterThanEqualAndIsAvailableTrue(Integer capacity);

    List<MeetingRoom> findByBuilding(String building);

    List<MeetingRoom> findByBuildingAndIsAvailableTrue(String building);

    List<MeetingRoom> findByCapacityGreaterThanEqual(Integer capacity);

    Long countByIsAvailableTrue();

    Long countByBuilding(String building);
}