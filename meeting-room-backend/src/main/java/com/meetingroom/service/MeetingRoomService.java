package com.meetingroom.service;

import com.meetingroom.entity.MeetingRoom;
import com.meetingroom.entity.User;
import com.meetingroom.repository.MeetingRoomRepository;
import com.meetingroom.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MeetingRoomService {


    private final MeetingRoomRepository meetingRoomRepository;
    private final ReservationRepository reservationRepository;

    public List<MeetingRoom> getAllRooms() {
        return meetingRoomRepository.findAll();
    }

    public List<MeetingRoom> getAvailableRooms() {
        return meetingRoomRepository.findByIsAvailableTrue();
    }

    @Transactional
    public MeetingRoom createRoom(User creator, MeetingRoom room) {
        if (meetingRoomRepository.existsByRoomNumber(room.getRoomNumber())) {
            throw new RuntimeException("会议室编号已存在");
        }

        room.setCreatedBy(creator);
        return meetingRoomRepository.save(room);
    }

    @Transactional
    public MeetingRoom updateRoom(Integer roomId, MeetingRoom roomDetails) {
        MeetingRoom room = meetingRoomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("会议室不存在"));

        String oldNumber = room.getRoomNumber();
        String newNumber = roomDetails.getRoomNumber();

        // 处理 null 和空字符串
        if (oldNumber == null) oldNumber = "";
        if (newNumber == null) newNumber = "";

        if (!oldNumber.trim().equals(newNumber.trim())) {
            // ✅ 关键修复：排除当前 roomId
            if (meetingRoomRepository.existsByRoomNumberAndRoomIdNot(newNumber.trim(), roomId)) {
                throw new RuntimeException("会议室编号已存在");
            }
        }

        room.setRoomName(roomDetails.getRoomName());
        room.setRoomNumber(newNumber.trim());
        room.setBuilding(roomDetails.getBuilding());
        room.setCapacity(roomDetails.getCapacity());
        room.setArea(roomDetails.getArea());
        room.setDescription(roomDetails.getDescription());
        room.setPhotoUrl(roomDetails.getPhotoUrl());
        room.setQrCodeUrl(roomDetails.getQrCodeUrl());
        room.setIsAvailable(roomDetails.getIsAvailable());

        return meetingRoomRepository.save(room);
    }

    @Transactional
    public void deleteRoom(Integer roomId) {
        MeetingRoom room = meetingRoomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("会议室不存在"));

        long reservationCount = reservationRepository.countByMeetingRoomRoomId(roomId);
        if (reservationCount > 0) {
            throw new RuntimeException("该会议室存在 " + reservationCount + " 条预约记录，无法删除！");
        }

        meetingRoomRepository.delete(room);
    }

    @Transactional
    public MeetingRoom setRoomAvailability(Integer roomId, Boolean isAvailable) {
        MeetingRoom room = meetingRoomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("会议室不存在"));

        room.setIsAvailable(isAvailable);
        return meetingRoomRepository.save(room);
    }

    public MeetingRoom getRoomById(Integer roomId) {
        return meetingRoomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("会议室不存在"));
    }

    public boolean existsByRoomNumber(String roomNumber) {
        return meetingRoomRepository.existsByRoomNumber(roomNumber);
    }

    public List<MeetingRoom> findByBuildingAndCapacityGreaterThanEqualAndIsAvailableTrue(String building, Integer capacity) {
        return meetingRoomRepository.findByBuildingAndCapacityGreaterThanEqualAndIsAvailableTrue(building, capacity);
    }

    public List<MeetingRoom> findByCapacityGreaterThanEqualAndIsAvailableTrue(Integer capacity) {
        return meetingRoomRepository.findByCapacityGreaterThanEqualAndIsAvailableTrue(capacity);
    }
}
