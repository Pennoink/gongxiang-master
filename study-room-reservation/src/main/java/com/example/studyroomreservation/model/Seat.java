package com.example.studyroomreservation.model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.ManyToOne;
import javax.persistence.JoinColumn;
import javax.persistence.Table;

/**
 * 座位模型
 * 对应数据库中的seats表
 */
@Entity
@Table(name = "seats")
public class Seat {

    /**
     * 座位ID，自增主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    /**
     * 自习室关联，多对一关系
     */
    @ManyToOne
    @JoinColumn(name = "room_id")
    private StudyRoom studyRoom;
    
    /**
     * 座位号
     */
    private int seatNumber;
    
    /**
     * 状态，如available（可用）、occupied（已占用）
     */
    private String status;

    /**
     * 获取座位ID
     * @return 座位ID
     */
    public int getId() {
        return id;
    }

    /**
     * 设置座位ID
     * @param id 座位ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * 获取自习室
     * @return 自习室
     */
    public StudyRoom getStudyRoom() {
        return studyRoom;
    }

    /**
     * 设置自习室
     * @param studyRoom 自习室
     */
    public void setStudyRoom(StudyRoom studyRoom) {
        this.studyRoom = studyRoom;
    }

    /**
     * 获取座位号
     * @return 座位号
     */
    public int getSeatNumber() {
        return seatNumber;
    }

    /**
     * 设置座位号
     * @param seatNumber 座位号
     */
    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    /**
     * 获取状态
     * @return 状态
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置状态
     * @param status 状态
     */
    public void setStatus(String status) {
        this.status = status;
    }
}