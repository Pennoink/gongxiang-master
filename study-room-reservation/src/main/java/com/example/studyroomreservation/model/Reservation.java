package com.example.studyroomreservation.model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.ManyToOne;
import javax.persistence.JoinColumn;
import javax.persistence.Table;
import javax.persistence.Column;
import java.util.Date;

/**
 * 预约模型
 * 对应数据库中的reservations表
 */
@Entity
@Table(name = "reservations")
public class Reservation {

    /**
     * 预约ID，自增主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    /**
     * 用户ID，外键
     */
    @Column(name = "user_id", nullable = false)
    private int userId;

    /**
     * 用户名
     */
    @Column(name = "user_name")
    private String userName;

    /**
     * 座位ID，外键
     */
    @Column(name = "seat_id", nullable = false)
    private int seatId;

    /**
     * 开始时间
     */
    @Column(name = "start_time", nullable = false)
    private Date startTime;

    /**
     * 结束时间
     */
    @Column(name = "end_time", nullable = false)
    private Date endTime;

    /**
     * 状态，默认值为active，可选值：active（活跃）、ended（已结束）
     */
    @Column(name = "status", nullable = false, columnDefinition = "varchar(20) default 'active'")
    private String status; // active, ended

    /**
     * 用户关联，多对一关系
     */
    @ManyToOne
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    /**
     * 座位关联，多对一关系
     */
    @ManyToOne
    @JoinColumn(name = "seat_id", insertable = false, updatable = false)
    private Seat seat;

    /**
     * 获取预约ID
     * @return 预约ID
     */
    public int getId() {
        return id;
    }

    /**
     * 设置预约ID
     * @param id 预约ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * 获取用户ID
     * @return 用户ID
     */
    public int getUserId() {
        return userId;
    }

    /**
     * 设置用户ID
     * @param userId 用户ID
     */
    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * 获取用户名
     * @return 用户名
     */
    public String getUserName() {
        return userName;
    }

    /**
     * 设置用户名
     * @param userName 用户名
     */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /**
     * 获取座位ID
     * @return 座位ID
     */
    public int getSeatId() {
        return seatId;
    }

    /**
     * 设置座位ID
     * @param seatId 座位ID
     */
    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }

    /**
     * 获取开始时间
     * @return 开始时间
     */
    public Date getStartTime() {
        return startTime;
    }

    /**
     * 设置开始时间
     * @param startTime 开始时间
     */
    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 获取结束时间
     * @return 结束时间
     */
    public Date getEndTime() {
        return endTime;
    }

    /**
     * 设置结束时间
     * @param endTime 结束时间
     */
    public void setEndTime(Date endTime) {
        this.endTime = endTime;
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

    /**
     * 获取用户
     * @return 用户
     */
    public User getUser() {
        return user;
    }

    /**
     * 设置用户
     * @param user 用户
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * 获取座位
     * @return 座位
     */
    public Seat getSeat() {
        return seat;
    }

    /**
     * 设置座位
     * @param seat 座位
     */
    public void setSeat(Seat seat) {
        this.seat = seat;
    }
}