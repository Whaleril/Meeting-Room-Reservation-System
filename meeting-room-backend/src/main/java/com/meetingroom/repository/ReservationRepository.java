package com.meetingroom.repository;

import com.meetingroom.entity.Reservation;
import com.meetingroom.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Integer> {
    @EntityGraph(attributePaths = {"user", "meetingRoom"})
    /**
     * 根据用户查询预约记录，按创建时间倒序排列
     */
    List<Reservation> findByUserOrderByCreatedAtDesc(User user);

    /**
     * 根据用户和状态查询预约记录，按创建时间倒序排列
     */
    List<Reservation> findByUserAndStatusOrderByCreatedAtDesc(User user, Reservation.ReservationStatus status);

    /**
     * 查询时间冲突的预约记录
     * 查询指定会议室在指定日期和时间段内状态为PENDING或APPROVED的预约
     */
    @Query("SELECT r FROM Reservation r WHERE " +
            "r.meetingRoom.roomId = :roomId AND r.status IN (0, 1) " +  // PENDING(0), APPROVED(1)
            "AND r.reservationDate = :date " +
            "AND ((r.startTime < :endTime AND r.endTime > :startTime)) " +
            "AND (:excludeReservationId IS NULL OR r.reservationId != :excludeReservationId)")
    List<Reservation> findConflictingReservations(@Param("roomId") Integer roomId,
                                                  @Param("date") LocalDate date,
                                                  @Param("startTime") LocalTime startTime,
                                                  @Param("endTime") LocalTime endTime,
                                                  @Param("excludeReservationId") Integer excludeReservationId);

    /**
     * 查询指定日期范围内的预约记录
     * 按会议室编号、预约日期、开始时间排序
     */
    @Query("SELECT r FROM Reservation r " +
            "LEFT JOIN FETCH r.user " +
            "LEFT JOIN FETCH r.meetingRoom " +
            "WHERE r.reservationDate BETWEEN :startDate AND :endDate " +
            "ORDER BY r.meetingRoom.roomNumber, r.reservationDate, r.startTime")
    List<Reservation> findWeeklyReservationsWithDetails(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * 根据状态查询预约记录，按创建时间倒序排列
     */
    List<Reservation> findByStatusOrderByCreatedAtDesc(Reservation.ReservationStatus status);


    /**
     * 查询指定日期之后的预约记录
     */
    List<Reservation> findByReservationDateGreaterThanEqualOrderByReservationDateAscStartTimeAsc(LocalDate date);

    /**
     * 查询指定日期之前的预约记录
     */
    List<Reservation> findByReservationDateLessThanEqualOrderByReservationDateDescStartTimeDesc(LocalDate date);

    /**
     * 查询指定日期范围内的预约记录
     */
    List<Reservation> findByReservationDateBetweenOrderByReservationDateAscStartTimeAsc(LocalDate startDate, LocalDate endDate);

    /**
     * 查询指定会议室在指定日期范围内的预约记录
     */
    @Query("SELECT r FROM Reservation r WHERE r.meetingRoom.roomId = :roomId " +
            "AND r.reservationDate BETWEEN :startDate AND :endDate " +
            "ORDER BY r.reservationDate, r.startTime")
    List<Reservation> findByMeetingRoomAndDateRange(@Param("roomId") Integer roomId,
                                                    @Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate);

    /**
     * 查询今天及以后的预约记录
     */
    @Query("SELECT r FROM Reservation r WHERE r.reservationDate >= CURRENT_DATE " +
            "ORDER BY r.reservationDate, r.startTime")
    List<Reservation> findUpcomingReservations();

    /**
     * 查询今天的预约记录
     */
    @Query("SELECT r FROM Reservation r WHERE r.reservationDate = CURRENT_DATE " +
            "ORDER BY r.startTime")
    List<Reservation> findTodayReservations();

    /**
     * 查询指定会议室今天的预约记录
     */
    @Query("SELECT r FROM Reservation r WHERE r.meetingRoom.roomId = :roomId " +
            "AND r.reservationDate = CURRENT_DATE " +
            "ORDER BY r.startTime")
    List<Reservation> findTodayReservationsByRoom(@Param("roomId") Integer roomId);

    /**
     * 查询需要确认使用的预约（已批准且在当前时间之后2小时内开始）
     */
    @Query("SELECT r FROM Reservation r WHERE r.status = 1 " +  // APPROVED
            "AND r.reservationDate = CURRENT_DATE " +
            "AND r.startTime <= :timeLimit " +
            "AND r.startTime >= CURRENT_TIME " +
            "ORDER BY r.startTime")
    List<Reservation> findReservationsToConfirm(@Param("timeLimit") LocalTime timeLimit);

    /**
     * 查询过期的预约（已批准但已过期的预约）
     */
    @Query("SELECT r FROM Reservation r WHERE r.status = 1 " +  // APPROVED
            "AND (r.reservationDate < CURRENT_DATE OR (r.reservationDate = CURRENT_DATE AND r.endTime < CURRENT_TIME)) " +
            "ORDER BY r.reservationDate DESC, r.endTime DESC")
    List<Reservation> findExpiredReservations();

    /**
     * 统计指定用户的预约数量
     */
    Long countByUser(User user);

    /**
     * 统计指定状态的预约数量
     */
    Long countByStatus(Reservation.ReservationStatus status);

    /**
     * 统计指定会议室的预约数量
     */
    Long countByMeetingRoomRoomId(Integer roomId);

    /**
     * 统计指定会议室和状态的预约数量
     */
    Long countByMeetingRoomRoomIdAndStatus(Integer roomId, Reservation.ReservationStatus status);

    /**
     * 检查指定会议室在指定时间段是否有冲突的预约
     */
    @Query("SELECT COUNT(r) > 0 FROM Reservation r WHERE " +
            "r.meetingRoom.roomId = :roomId AND r.status IN (0, 1) " +  // PENDING, APPROVED
            "AND r.reservationDate = :date " +
            "AND ((r.startTime < :endTime AND r.endTime > :startTime)) " +
            "AND (:excludeReservationId IS NULL OR r.reservationId != :excludeReservationId)")
    Boolean existsConflictingReservation(@Param("roomId") Integer roomId,
                                         @Param("date") LocalDate date,
                                         @Param("startTime") LocalTime startTime,
                                         @Param("endTime") LocalTime endTime,
                                         @Param("excludeReservationId") Long excludeReservationId);

    /**
     * 查询需要自动完成的预约（已批准且已过结束时间）
     */
    @Query("SELECT r FROM Reservation r WHERE r.status = 1 " +  // APPROVED
            "AND (r.reservationDate < CURRENT_DATE OR (r.reservationDate = CURRENT_DATE AND r.endTime < CURRENT_TIME)) " +
            "ORDER BY r.reservationDate, r.endTime")
    List<Reservation> findReservationsToAutoComplete();

    @Query("SELECT r FROM Reservation r " +
            "LEFT JOIN FETCH r.user " +
            "LEFT JOIN FETCH r.meetingRoom " +
            "WHERE r.reservationId = :id")
    Optional<Reservation> findWithDetailsById(@Param("id") Integer id);
    /**
     * 查询所有预约记录（包含用户和会议室信息）
     */
    @Query("SELECT r FROM Reservation r LEFT JOIN FETCH r.user LEFT JOIN FETCH r.meetingRoom ORDER BY r.createdAt DESC")
    List<Reservation> findAllWithDetails();

    /**
     * 根据状态查询预约记录（包含用户和会议室信息）
     */
    @Query("SELECT r FROM Reservation r LEFT JOIN FETCH r.user LEFT JOIN FETCH r.meetingRoom WHERE r.status = :status ORDER BY r.createdAt DESC")
    List<Reservation> findByStatusWithDetails(@Param("status") Reservation.ReservationStatus status);
}