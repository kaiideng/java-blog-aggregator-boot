package cz.jiripinkas.jba.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Table(name = "user_interaction_analysis")
public class UserInteractionAnalysis {

    @Id
    @GeneratedValue
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(nullable = false)
    private Integer interactionType;

    private Date interactionDate;

    private Integer interactionDuration;

    private String interactionMetadata;

    // 构造函数
    public UserInteractionAnalysis() {
        this.interactionDate = new Date();
        this.interactionDuration = 0;
    }

    // getter和setter方法
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public Integer getInteractionType() {
        return interactionType;
    }

    public void setInteractionType(Integer interactionType) {
        this.interactionType = interactionType;
    }

    public Date getInteractionDate() {
        return interactionDate;
    }

    public void setInteractionDate(Date interactionDate) {
        this.interactionDate = interactionDate;
    }

    public Integer getInteractionDuration() {
        return interactionDuration;
    }

    public void setInteractionDuration(Integer interactionDuration) {
        this.interactionDuration = interactionDuration;
    }

    public String getInteractionMetadata() {
        return interactionMetadata;
    }

    public void setInteractionMetadata(String interactionMetadata) {
        this.interactionMetadata = interactionMetadata;
    }
}